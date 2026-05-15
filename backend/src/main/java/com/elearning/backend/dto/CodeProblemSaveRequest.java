package com.elearning.backend.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class CodeProblemSaveRequest {
    private Long id;

    @NotBlank(message = "题目标题不能为空")
    private String title;

    private String description;

    @NotBlank(message = "方法名不能为空")
    private String methodName;

    @NotBlank(message = "模板代码不能为空")
    private String templateCode;

    @NotNull(message = "排序不能为空")
    private Integer sortOrder;
}
