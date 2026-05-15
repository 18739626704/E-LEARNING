package com.elearning.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.elearning.backend.common.ApiResponse;
import com.elearning.backend.common.exception.BusinessException;
import com.elearning.backend.dto.CodeProblemSaveRequest;
import com.elearning.backend.dto.CodeTestCaseSaveRequest;
import com.elearning.backend.entity.CodeProblem;
import com.elearning.backend.entity.CodeTestCase;
import com.elearning.backend.mapper.CodeProblemMapper;
import com.elearning.backend.mapper.CodeTestCaseMapper;
import com.elearning.backend.util.AuthUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/code-problem")
public class CodeProblemController {

    @Resource
    private CodeProblemMapper codeProblemMapper;
    @Resource
    private CodeTestCaseMapper codeTestCaseMapper;

    @GetMapping("/list")
    public ApiResponse<List<CodeProblem>> list() {
        AuthUtil.checkLogin();
        return ApiResponse.success(codeProblemMapper.selectList(new LambdaQueryWrapper<CodeProblem>()
                .orderByAsc(CodeProblem::getSortOrder)
                .orderByAsc(CodeProblem::getId)));
    }

    @GetMapping("/admin/list")
    public ApiResponse<List<CodeProblem>> adminList() {
        AuthUtil.checkAdmin();
        return ApiResponse.success(codeProblemMapper.selectList(new LambdaQueryWrapper<CodeProblem>()
                .orderByAsc(CodeProblem::getSortOrder)
                .orderByAsc(CodeProblem::getId)));
    }

    @PostMapping("/admin/save")
    public ApiResponse<Void> save(@RequestBody @Validated CodeProblemSaveRequest request) {
        AuthUtil.checkAdmin();
        LocalDateTime now = LocalDateTime.now();
        if (request.getId() == null) {
            CodeProblem problem = new CodeProblem();
            BeanUtils.copyProperties(request, problem);
            problem.setCreateTime(now);
            problem.setUpdateTime(now);
            codeProblemMapper.insert(problem);
        } else {
            CodeProblem problem = codeProblemMapper.selectById(request.getId());
            if (problem == null) {
                throw new BusinessException("编程题不存在");
            }
            BeanUtils.copyProperties(request, problem);
            problem.setUpdateTime(now);
            codeProblemMapper.updateById(problem);
        }
        return ApiResponse.success("保存成功", null);
    }

    @DeleteMapping("/admin/{id}")
    @Transactional(rollbackFor = Exception.class)
    public ApiResponse<Void> delete(@PathVariable Long id) {
        AuthUtil.checkAdmin();
        codeProblemMapper.deleteById(id);
        codeTestCaseMapper.delete(new LambdaQueryWrapper<CodeTestCase>()
                .eq(CodeTestCase::getProblemId, id));
        return ApiResponse.success("删除成功", null);
    }

    @GetMapping("/test-case/list")
    public ApiResponse<List<CodeTestCase>> testCaseList(@RequestParam Long problemId) {
        AuthUtil.checkAdmin();
        return ApiResponse.success(codeTestCaseMapper.selectList(new LambdaQueryWrapper<CodeTestCase>()
                .eq(CodeTestCase::getProblemId, problemId)
                .orderByAsc(CodeTestCase::getSortOrder)
                .orderByAsc(CodeTestCase::getId)));
    }

    @PostMapping("/test-case/save")
    public ApiResponse<Void> saveTestCase(@RequestBody @Validated CodeTestCaseSaveRequest request) {
        AuthUtil.checkAdmin();
        LocalDateTime now = LocalDateTime.now();
        if (request.getId() == null) {
            CodeTestCase testCase = new CodeTestCase();
            BeanUtils.copyProperties(request, testCase);
            testCase.setCreateTime(now);
            testCase.setUpdateTime(now);
            codeTestCaseMapper.insert(testCase);
        } else {
            CodeTestCase testCase = codeTestCaseMapper.selectById(request.getId());
            if (testCase == null) {
                throw new BusinessException("测试用例不存在");
            }
            BeanUtils.copyProperties(request, testCase);
            testCase.setUpdateTime(now);
            codeTestCaseMapper.updateById(testCase);
        }
        return ApiResponse.success("保存成功", null);
    }

    @DeleteMapping("/test-case/{id}")
    public ApiResponse<Void> deleteTestCase(@PathVariable Long id) {
        AuthUtil.checkAdmin();
        codeTestCaseMapper.deleteById(id);
        return ApiResponse.success("删除成功", null);
    }
}
