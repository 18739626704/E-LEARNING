package com.elearning.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.elearning.backend.common.ApiResponse;
import com.elearning.backend.common.exception.BusinessException;
import com.elearning.backend.dto.ChapterSaveRequest;
import com.elearning.backend.entity.Chapter;
import com.elearning.backend.mapper.ChapterMapper;
import com.elearning.backend.util.AuthUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/chapter")
public class ChapterController {

    @Resource
    private ChapterMapper chapterMapper;

    @GetMapping("/list")
    public ApiResponse<List<Chapter>> list(@RequestParam Long courseId) {
        List<Chapter> chapters = chapterMapper.selectList(new LambdaQueryWrapper<Chapter>()
                .eq(Chapter::getCourseId, courseId)
                .orderByAsc(Chapter::getSortOrder)
                .orderByAsc(Chapter::getId));
        return ApiResponse.success(chapters);
    }

    @PostMapping("/admin/save")
    public ApiResponse<Chapter> save(@RequestBody @Validated ChapterSaveRequest request) {
        AuthUtil.checkAdmin();
        LocalDateTime now = LocalDateTime.now();
        Chapter chapter;
        if (request.getId() == null) {
            chapter = new Chapter();
            BeanUtils.copyProperties(request, chapter);
            chapter.setCreateTime(now);
            chapter.setUpdateTime(now);
            chapterMapper.insert(chapter);
        } else {
            chapter = chapterMapper.selectById(request.getId());
            if (chapter == null) {
                throw new BusinessException("章节不存在");
            }
            BeanUtils.copyProperties(request, chapter);
            chapter.setUpdateTime(now);
            chapterMapper.updateById(chapter);
        }
        return ApiResponse.success(chapter);
    }
}
