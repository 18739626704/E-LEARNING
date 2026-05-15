package com.elearning.backend.controller;

import com.elearning.backend.common.ApiResponse;
import com.elearning.backend.dto.CodeRunRequest;
import com.elearning.backend.service.CodeJudgeService;
import com.elearning.backend.util.AuthUtil;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Map;

@RestController
@RequestMapping("/api/code")
public class CodeJudgeController {

    @Resource
    private CodeJudgeService codeJudgeService;

    @PostMapping("/run-demo")
    public ApiResponse<Map<String, Object>> runDemo(@RequestBody @Validated CodeRunRequest request) {
        AuthUtil.checkLogin();
        return ApiResponse.success(codeJudgeService.runDemoAddProblem(request.getSourceCode()));
    }
}
