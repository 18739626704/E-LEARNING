<template>
  <section>
    <div class="section-head">
      <div>
        <p class="eyebrow">Courses</p>
        <h1>课程管理</h1>
        <p class="muted">维护课程基础信息、分类、难度、排序和发布状态。</p>
      </div>
      <button class="secondary" @click="resetForm">{{ form.id ? "切换为新增课程" : "新增课程" }}</button>
    </div>

    <p class="error-text" v-if="error">{{ error }}</p>
    <p class="success-text" v-if="message">{{ message }}</p>

    <div class="admin-editor">
      <article class="card">
        <h2 class="title">{{ form.id ? "编辑课程" : "新增课程" }}</h2>
        <input v-model.trim="form.title" placeholder="课程名称" />
        <textarea v-model.trim="form.intro" rows="3" placeholder="课程简介"></textarea>
        <input v-model.trim="form.coverUrl" placeholder="封面图 URL（可选）" />
        <div class="form-grid">
          <input v-model.trim="form.category" placeholder="分类，例如：后端开发" />
          <select v-model="form.difficulty">
            <option value="初级">初级</option>
            <option value="中级">中级</option>
            <option value="高级">高级</option>
          </select>
          <input v-model.number="form.sortOrder" type="number" placeholder="排序" />
          <select v-model.number="form.published">
            <option :value="1">发布</option>
            <option :value="0">下架</option>
          </select>
        </div>
        <div class="row-actions">
          <button class="primary" @click="saveCourse">保存课程</button>
          <button class="secondary" @click="resetForm">{{ form.id ? "取消编辑" : "重置表单" }}</button>
        </div>
      </article>

      <article class="card">
        <h2 class="title">课程列表</h2>
        <div class="admin-list">
          <div class="admin-row course-row" v-for="course in courses" :key="course.id">
            <div>
              <strong>{{ course.title }}</strong>
              <div class="muted">{{ course.category || "未分类" }} · {{ course.difficulty || "未设置" }}</div>
              <small>{{ course.intro || "暂无简介" }}</small>
            </div>
            <div class="row-actions">
              <span class="status-pill" :class="{ 'muted-pill': !course.published }">
                {{ course.published ? "已发布" : "未发布" }}
              </span>
              <button class="secondary" @click="editCourse(course)">编辑</button>
              <button class="secondary" @click="togglePublish(course)">
                {{ course.published ? "下架" : "发布" }}
              </button>
              <button class="secondary danger" @click="deleteCourse(course)">删除</button>
            </div>
          </div>
        </div>
      </article>
    </div>
  </section>
</template>

<script setup>
import { onMounted, reactive, ref } from "vue";
import http from "../api";

const courses = ref([]);
const error = ref("");
const message = ref("");
const form = reactive(getEmptyForm());

function getEmptyForm() {
  return {
    id: null,
    title: "",
    intro: "",
    coverUrl: "",
    difficulty: "初级",
    category: "",
    published: 1,
    sortOrder: 1
  };
}

function assignForm(data) {
  Object.assign(form, data);
}

function resetForm() {
  assignForm(getEmptyForm());
}

async function loadCourses() {
  courses.value = await http.get("/api/course/admin/list");
}

async function saveCourse() {
  error.value = "";
  message.value = "";
  try {
    await http.post("/api/course/admin/save", form);
    message.value = form.id ? "课程已更新" : "课程已新增";
    resetForm();
    await loadCourses();
  } catch (e) {
    error.value = e.message;
  }
}

function editCourse(course) {
  assignForm({ ...getEmptyForm(), ...course });
}

async function togglePublish(course) {
  error.value = "";
  message.value = "";
  try {
    await http.post("/api/course/admin/save", {
      ...course,
      published: course.published ? 0 : 1
    });
    message.value = course.published ? "课程已下架" : "课程已发布";
    await loadCourses();
  } catch (e) {
    error.value = e.message;
  }
}

async function deleteCourse(course) {
  if (!window.confirm(`确认删除课程「${course.title}」吗？`)) {
    return;
  }
  error.value = "";
  message.value = "";
  try {
    await http.delete(`/api/course/admin/${course.id}`);
    message.value = "课程已删除";
    await loadCourses();
  } catch (e) {
    error.value = e.message;
  }
}

onMounted(loadCourses);
</script>
