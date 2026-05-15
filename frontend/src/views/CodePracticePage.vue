<template>
  <section class="grid grid-2">
    <article class="card">
      <h2 class="title">在线编程</h2>
      <select v-model.number="selectedProblemId" @change="handleProblemChange">
        <option v-for="p in problems" :key="p.id" :value="p.id">{{ p.title }}</option>
      </select>
      <p>题目描述：{{ currentProblem?.description || "请先选择题目" }}</p>
      <p>方法名：<code>{{ currentProblem?.methodName || "-" }}</code></p>
      <p style="color: #7a5a37;">小屏可浏览，建议使用 PC 获得最佳体验。编辑器支持 Tab 缩进。</p>
      <div class="code-toolbar">
        <button class="secondary" @click="formatCode">整理缩进</button>
        <button class="secondary" @click="restoreTemplate" :disabled="!currentProblem">恢复模板</button>
      </div>
      <textarea
        ref="codeEditor"
        v-model="code"
        class="code-editor"
        rows="18"
        spellcheck="false"
        @keydown.tab.prevent="insertTab"
        @keydown.ctrl.enter.prevent="runCode"
      ></textarea>
      <button class="primary" @click="runCode">运行判题</button>
      <pre class="error-text compile-error" v-if="error">{{ error }}</pre>
    </article>
    <article class="card">
      <h3 class="title">运行结果</h3>
      <p v-if="!result">还没有运行记录。</p>
      <template v-else>
        <p>是否通过：{{ result.passed ? "通过" : "未通过" }}</p>
        <p>通过数：{{ result.passCount }}/{{ result.total }}</p>
        <p>耗时：{{ result.costMs }} ms</p>
        <div v-for="(item, idx) in result.cases" :key="idx" style="margin-bottom: 10px;">
          <strong>Case {{ idx + 1 }}</strong>
          <div>输入：{{ item.input.join(", ") }}</div>
          <div>期望：{{ item.expected }}，实际：{{ item.actual }}</div>
          <div>结果：{{ item.pass ? "通过" : "未通过" }}</div>
        </div>
      </template>
    </article>
  </section>
</template>

<script setup>
import { computed, onMounted, ref } from "vue";
import { useRoute } from "vue-router";
import http from "../api";

const route = useRoute();
const problems = ref([]);
const selectedProblemId = ref(null);
const code = ref("");
const codeEditor = ref(null);
const error = ref("");
const result = ref(null);
const currentProblem = computed(() => problems.value.find((x) => x.id === selectedProblemId.value));

async function runCode() {
  error.value = "";
  result.value = null;
  try {
    result.value = await http.post("/api/code/run-problem", {
      problemId: selectedProblemId.value,
      sourceCode: code.value
    });
  } catch (e) {
    error.value = e.message;
  }
}

function insertTab() {
  const textarea = codeEditor.value;
  if (!textarea) {
    return;
  }
  const start = textarea.selectionStart;
  const end = textarea.selectionEnd;
  code.value = `${code.value.slice(0, start)}    ${code.value.slice(end)}`;
  requestAnimationFrame(() => {
    textarea.selectionStart = start + 4;
    textarea.selectionEnd = start + 4;
  });
}

function restoreTemplate() {
  if (currentProblem.value) {
    code.value = currentProblem.value.templateCode;
  }
}

function formatCode() {
  let indent = 0;
  code.value = code.value
    .split("\n")
    .map((line) => {
      const trimmed = line.trim();
      if (!trimmed) {
        return "";
      }
      const startsWithClosingBrace = trimmed.startsWith("}");
      const lineIndent = startsWithClosingBrace ? Math.max(0, indent - 1) : indent;
      const formatted = `${"    ".repeat(lineIndent)}${trimmed}`;
      const opens = (trimmed.match(/\{/g) || []).length;
      const closes = (trimmed.match(/\}/g) || []).length;
      const consumedClosingBrace = startsWithClosingBrace ? 1 : 0;
      indent = Math.max(0, lineIndent + opens - Math.max(0, closes - consumedClosingBrace));
      return formatted;
    })
    .join("\n");
}

function handleProblemChange() {
  const current = currentProblem.value;
  if (current) {
    code.value = current.templateCode;
  }
}

onMounted(async () => {
  problems.value = await http.get("/api/code-problem/list");
  if (problems.value.length) {
    const queryProblemId = Number(route.query.problem);
    const matched = problems.value.find((item) => item.id === queryProblemId);
    selectedProblemId.value = matched ? matched.id : problems.value[0].id;
    handleProblemChange();
  }
});
</script>
