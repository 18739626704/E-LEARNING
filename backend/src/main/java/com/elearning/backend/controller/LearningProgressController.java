package com.elearning.backend.controller;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.elearning.backend.common.ApiResponse;
import com.elearning.backend.common.exception.BusinessException;
import com.elearning.backend.entity.CodeSubmission;
import com.elearning.backend.entity.Chapter;
import com.elearning.backend.entity.LearningProgress;
import com.elearning.backend.entity.SysUser;
import com.elearning.backend.mapper.ChapterMapper;
import com.elearning.backend.mapper.CodeSubmissionMapper;
import com.elearning.backend.mapper.LearningProgressMapper;
import com.elearning.backend.mapper.SysUserMapper;
import com.elearning.backend.util.AuthUtil;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/progress")
public class LearningProgressController {

    @Resource
    private LearningProgressMapper learningProgressMapper;
    @Resource
    private SysUserMapper sysUserMapper;
    @Resource
    private CodeSubmissionMapper codeSubmissionMapper;
    @Resource
    private ChapterMapper chapterMapper;

    @PostMapping("/study")
    public ApiResponse<Void> markStudy(@RequestParam Long courseId, @RequestParam Long chapterId) {
        AuthUtil.checkLogin();
        Chapter chapter = chapterMapper.selectById(chapterId);
        if (chapter == null) {
            throw new BusinessException("章节不存在");
        }
        if (!chapter.getCourseId().equals(courseId)) {
            throw new BusinessException("章节不属于当前课程");
        }
        upsertProgress(StpUtil.getLoginIdAsLong(), courseId, chapterId, null, null);
        return ApiResponse.success("记录成功", null);
    }

    @GetMapping("/my")
    public ApiResponse<Map<String, Object>> myProgress() {
        AuthUtil.checkLogin();
        return ApiResponse.success(buildUserProgress(StpUtil.getLoginIdAsLong()));
    }

    @GetMapping("/admin/list")
    public ApiResponse<List<Map<String, Object>>> adminList() {
        AuthUtil.checkAdmin();
        List<SysUser> users = sysUserMapper.selectList(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getRole, "USER")
                .orderByDesc(SysUser::getId));
        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        for (SysUser user : users) {
            Map<String, Object> row = buildUserProgress(user.getId());
            row.put("userId", user.getId());
            row.put("username", user.getUsername());
            row.put("nickname", user.getNickname());
            result.add(row);
        }
        return ApiResponse.success(result);
    }

    @GetMapping("/course")
    public ApiResponse<List<LearningProgress>> courseProgress(@RequestParam Long courseId) {
        AuthUtil.checkLogin();
        List<LearningProgress> list = learningProgressMapper.selectList(new LambdaQueryWrapper<LearningProgress>()
                .eq(LearningProgress::getUserId, StpUtil.getLoginIdAsLong())
                .eq(LearningProgress::getCourseId, courseId)
                .orderByAsc(LearningProgress::getChapterId));
        return ApiResponse.success(list);
    }

    public void upsertProgress(Long userId, Long courseId, Long chapterId, Integer practiceScore, Integer practiceTotal) {
        LocalDateTime now = LocalDateTime.now();
        LearningProgress progress = learningProgressMapper.selectOne(new LambdaQueryWrapper<LearningProgress>()
                .eq(LearningProgress::getUserId, userId)
                .eq(LearningProgress::getChapterId, chapterId));
        if (progress == null) {
            progress = new LearningProgress();
            progress.setUserId(userId);
            progress.setCourseId(courseId);
            progress.setChapterId(chapterId);
            progress.setChapterStudied(1);
            progress.setPracticeCompleted(practiceScore == null ? 0 : 1);
            progress.setPracticeScore(practiceScore == null ? 0 : practiceScore);
            progress.setPracticeTotal(practiceTotal == null ? 0 : practiceTotal);
            progress.setLastStudyTime(now);
            progress.setCreateTime(now);
            progress.setUpdateTime(now);
            learningProgressMapper.insert(progress);
            return;
        }
        progress.setChapterStudied(1);
        progress.setLastStudyTime(now);
        if (practiceScore != null && practiceTotal != null) {
            progress.setPracticeCompleted(1);
            progress.setPracticeScore(practiceScore);
            progress.setPracticeTotal(practiceTotal);
        }
        progress.setUpdateTime(now);
        learningProgressMapper.updateById(progress);
    }

    private Map<String, Object> buildUserProgress(Long userId) {
        List<LearningProgress> list = learningProgressMapper.selectList(new LambdaQueryWrapper<LearningProgress>()
                .eq(LearningProgress::getUserId, userId)
                .orderByDesc(LearningProgress::getLastStudyTime));
        Set<Long> courseSet = new HashSet<Long>();
        int studiedChapters = 0;
        int completedPractice = 0;
        int practiceScoreTotal = 0;
        int practiceQuestionTotal = 0;
        for (LearningProgress item : list) {
            if (item.getCourseId() != null) {
                courseSet.add(item.getCourseId());
            }
            if (Integer.valueOf(1).equals(item.getChapterStudied())) {
                studiedChapters++;
            }
            if (Integer.valueOf(1).equals(item.getPracticeCompleted())) {
                completedPractice++;
                practiceScoreTotal += item.getPracticeScore() == null ? 0 : item.getPracticeScore();
                practiceQuestionTotal += item.getPracticeTotal() == null ? 0 : item.getPracticeTotal();
            }
        }
        List<CodeSubmission> submissions = codeSubmissionMapper.selectList(new LambdaQueryWrapper<CodeSubmission>()
                .eq(CodeSubmission::getUserId, userId));
        int codeSubmissionCount = submissions.size();
        int codePassedCount = 0;
        for (CodeSubmission submission : submissions) {
            if (Integer.valueOf(1).equals(submission.getPassed())) {
                codePassedCount++;
            }
        }
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("studiedCourses", courseSet.size());
        result.put("studiedChapters", studiedChapters);
        result.put("completedPractice", completedPractice);
        result.put("practiceScoreTotal", practiceScoreTotal);
        result.put("practiceQuestionTotal", practiceQuestionTotal);
        result.put("codeSubmissionCount", codeSubmissionCount);
        result.put("codePassedCount", codePassedCount);
        result.put("latestStudyTime", list.isEmpty() ? null : list.get(0).getLastStudyTime());
        return result;
    }
}
