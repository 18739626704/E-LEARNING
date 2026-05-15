package com.elearning.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.elearning.backend.common.ApiResponse;
import com.elearning.backend.common.exception.BusinessException;
import com.elearning.backend.dto.CourseSaveRequest;
import com.elearning.backend.entity.Course;
import com.elearning.backend.mapper.CourseMapper;
import com.elearning.backend.util.AuthUtil;
import org.springframework.beans.BeanUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/course")
public class CourseController {

    @Resource
    private CourseMapper courseMapper;

    @GetMapping("/list")
    public ApiResponse<List<Course>> list() {
        List<Course> courses = courseMapper.selectList(new LambdaQueryWrapper<Course>()
                .eq(Course::getPublished, 1)
                .orderByAsc(Course::getSortOrder)
                .orderByDesc(Course::getId));
        return ApiResponse.success(courses);
    }

    @GetMapping("/admin/list")
    public ApiResponse<List<Course>> adminList() {
        AuthUtil.checkAdmin();
        List<Course> courses = courseMapper.selectList(new LambdaQueryWrapper<Course>()
                .orderByAsc(Course::getSortOrder)
                .orderByDesc(Course::getId));
        return ApiResponse.success(courses);
    }

    @GetMapping("/{id}")
    public ApiResponse<Course> detail(@PathVariable Long id) {
        return ApiResponse.success(courseMapper.selectById(id));
    }

    @PostMapping("/admin/save")
    public ApiResponse<Course> save(@RequestBody @Validated CourseSaveRequest request) {
        AuthUtil.checkAdmin();
        LocalDateTime now = LocalDateTime.now();
        Course course;
        if (request.getId() == null) {
            course = new Course();
            BeanUtils.copyProperties(request, course);
            course.setCreateTime(now);
            course.setUpdateTime(now);
            courseMapper.insert(course);
        } else {
            course = courseMapper.selectById(request.getId());
            if (course == null) {
                throw new BusinessException("课程不存在");
            }
            BeanUtils.copyProperties(request, course);
            course.setUpdateTime(now);
            courseMapper.updateById(course);
        }
        return ApiResponse.success(course);
    }

    @DeleteMapping("/admin/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        AuthUtil.checkAdmin();
        Course course = courseMapper.selectById(id);
        if (course == null) {
            throw new BusinessException("课程不存在");
        }
        courseMapper.deleteById(id);
        return ApiResponse.success("删除成功", null);
    }
}
