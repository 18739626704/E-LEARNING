package com.elearning.backend.service;

import com.elearning.backend.common.exception.BusinessException;
import org.springframework.stereotype.Service;

import javax.tools.DiagnosticCollector;
import javax.tools.FileObject;
import javax.tools.ForwardingJavaFileManager;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileManager;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.StandardJavaFileManager;
import javax.tools.ToolProvider;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URI;
import java.security.Permission;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Service
public class CodeJudgeService {

    public Map<String, Object> runDemoAddProblem(String sourceCode) {
        checkForbiddenCode(sourceCode);
        Class<?> solutionClass = compile(sourceCode);
        Object instance;
        Method method;
        try {
            instance = solutionClass.newInstance();
            method = solutionClass.getMethod("add", int.class, int.class);
        } catch (Exception e) {
            throw new BusinessException("代码结构错误，请实现 public int add(int a, int b) 方法");
        }

        int[][] testCases = new int[][]{{1, 2, 3}, {10, 20, 30}, {-5, 8, 3}, {0, 0, 0}};
        List<Map<String, Object>> caseResults = new ArrayList<Map<String, Object>>();
        int passCount = 0;
        long start = System.currentTimeMillis();

        for (int[] item : testCases) {
            int actual = invokeWithTimeout(instance, method, item[0], item[1]);
            boolean pass = actual == item[2];
            if (pass) {
                passCount++;
            }
            Map<String, Object> row = new HashMap<String, Object>();
            row.put("input", Arrays.asList(item[0], item[1]));
            row.put("expected", item[2]);
            row.put("actual", actual);
            row.put("pass", pass);
            caseResults.add(row);
        }

        Map<String, Object> result = new HashMap<String, Object>();
        result.put("passed", passCount == testCases.length);
        result.put("passCount", passCount);
        result.put("total", testCases.length);
        result.put("costMs", System.currentTimeMillis() - start);
        result.put("cases", caseResults);
        return result;
    }

    private void checkForbiddenCode(String sourceCode) {
        String[] denyList = new String[]{
                "System.exit",
                "Runtime.getRuntime().exec",
                "ProcessBuilder",
                "java.io.File",
                "java.net.",
                "Class.forName"
        };
        for (String keyword : denyList) {
            if (sourceCode.contains(keyword)) {
                throw new BusinessException("代码包含受限调用: " + keyword);
            }
        }
    }

    private int invokeWithTimeout(final Object instance, final Method method, final int a, final int b) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Future<Integer> future = executor.submit(new Callable<Integer>() {
            @Override
            public Integer call() throws Exception {
                SecurityManager old = null;
                boolean securityManagerEnabled = isLegacySecurityManagerAvailable();
                if (securityManagerEnabled) {
                    old = System.getSecurityManager();
                    System.setSecurityManager(new SandboxSecurityManager());
                }
                try {
                    Object ret = method.invoke(instance, a, b);
                    if (!(ret instanceof Integer)) {
                        throw new BusinessException("返回值必须是 int");
                    }
                    return (Integer) ret;
                } finally {
                    if (securityManagerEnabled) {
                        System.setSecurityManager(old);
                    }
                }
            }
        });
        try {
            return future.get(1500, TimeUnit.MILLISECONDS);
        } catch (TimeoutException e) {
            future.cancel(true);
            throw new BusinessException("执行超时");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BusinessException("执行被中断");
        } catch (ExecutionException e) {
            throw new BusinessException("执行失败: " + e.getCause().getMessage());
        } finally {
            executor.shutdownNow();
        }
    }

    private boolean isLegacySecurityManagerAvailable() {
        String version = System.getProperty("java.specification.version", "8");
        try {
            int major = version.startsWith("1.") ? Integer.parseInt(version.substring(2)) : Integer.parseInt(version);
            return major <= 8;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private Class<?> compile(String sourceCode) {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) {
            throw new BusinessException("当前环境缺少 JavaCompiler，请使用 JDK 运行服务");
        }
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<JavaFileObject>();
        StandardJavaFileManager standardFileManager = compiler.getStandardFileManager(diagnostics, null, null);
        MemoryClassFileManager fileManager = new MemoryClassFileManager(standardFileManager);
        JavaFileObject sourceObject = new SourceJavaFileObject("Solution", sourceCode);

        Boolean success = compiler.getTask(null, fileManager, diagnostics, null, null, Arrays.asList(sourceObject)).call();
        if (!Boolean.TRUE.equals(success)) {
            StringBuilder message = new StringBuilder();
            diagnostics.getDiagnostics().forEach(diag -> message.append(diag.getMessage(null)).append("; "));
            throw new BusinessException("编译失败: " + message.toString());
        }
        try {
            MemoryClassLoader loader = new MemoryClassLoader(fileManager.getAllClassBytes());
            return loader.loadClass("Solution");
        } catch (ClassNotFoundException e) {
            throw new BusinessException("加载编译结果失败");
        }
    }

    private static class SandboxSecurityManager extends SecurityManager {
        @Override
        public void checkPermission(Permission perm) {
            // allow common permission checks
        }

        @Override
        public void checkPermission(Permission perm, Object context) {
            // allow common permission checks
        }

        @Override
        public void checkExit(int status) {
            throw new SecurityException("禁止调用 System.exit");
        }

        @Override
        public void checkExec(String cmd) {
            throw new SecurityException("禁止执行外部命令");
        }

        @Override
        public void checkRead(String file) {
            throw new SecurityException("禁止读取文件");
        }

        @Override
        public void checkWrite(String file) {
            throw new SecurityException("禁止写入文件");
        }

        @Override
        public void checkDelete(String file) {
            throw new SecurityException("禁止删除文件");
        }

        @Override
        public void checkConnect(String host, int port) {
            throw new SecurityException("禁止网络访问");
        }
    }

    private static class SourceJavaFileObject extends SimpleJavaFileObject {
        private final String content;

        SourceJavaFileObject(String className, String content) {
            super(URI.create("string:///" + className.replace('.', '/') + Kind.SOURCE.extension), Kind.SOURCE);
            this.content = content;
        }

        @Override
        public CharSequence getCharContent(boolean ignoreEncodingErrors) {
            return content;
        }
    }

    private static class ByteArrayJavaFileObject extends SimpleJavaFileObject {
        private final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        ByteArrayJavaFileObject(String className, Kind kind) {
            super(URI.create("bytes:///" + className.replace('.', '/') + kind.extension), kind);
        }

        @Override
        public ByteArrayOutputStream openOutputStream() {
            return outputStream;
        }

        byte[] getBytes() {
            return outputStream.toByteArray();
        }
    }

    private static class MemoryClassFileManager extends ForwardingJavaFileManager<StandardJavaFileManager> {
        private final Map<String, ByteArrayJavaFileObject> byteCodeMap = new HashMap<String, ByteArrayJavaFileObject>();

        MemoryClassFileManager(StandardJavaFileManager fileManager) {
            super(fileManager);
        }

        @Override
        public JavaFileObject getJavaFileForOutput(Location location, String className, JavaFileObject.Kind kind, FileObject sibling) {
            ByteArrayJavaFileObject byteCode = new ByteArrayJavaFileObject(className, kind);
            byteCodeMap.put(className, byteCode);
            return byteCode;
        }

        Map<String, byte[]> getAllClassBytes() {
            Map<String, byte[]> map = new HashMap<String, byte[]>();
            for (Map.Entry<String, ByteArrayJavaFileObject> entry : byteCodeMap.entrySet()) {
                map.put(entry.getKey(), entry.getValue().getBytes());
            }
            return map;
        }

        @Override
        public void close() throws IOException {
            super.close();
            byteCodeMap.clear();
        }
    }

    private static class MemoryClassLoader extends ClassLoader {
        private final Map<String, byte[]> classBytes;

        MemoryClassLoader(Map<String, byte[]> classBytes) {
            this.classBytes = classBytes;
        }

        @Override
        protected Class<?> findClass(String name) throws ClassNotFoundException {
            byte[] bytes = classBytes.get(name);
            if (bytes == null) {
                return super.findClass(name);
            }
            return defineClass(name, bytes, 0, bytes.length);
        }
    }
}
