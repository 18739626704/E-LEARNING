<template>
  <section class="grid grid-2">
    <article class="card">
      <p class="eyebrow">Course Detail</p>
      <h2 class="title">{{ course?.title || "课程详情" }}</h2>
      <p class="muted">{{ course?.intro || "暂无简介" }}</p>
      <div style="display: flex; gap: 10px; flex-wrap: wrap; margin-top: 18px;">
        <span class="status-pill">分类：{{ course?.category || "未分类" }}</span>
        <span class="status-pill">难度：{{ course?.difficulty || "未设置" }}</span>
      </div>
    </article>
    <article class="card">
      <h3 class="title">章节目录</h3>
      <div class="admin-list">
        <div class="admin-row" v-for="chapter in chapters" :key="chapter.id">
          <div>
            <strong>{{ chapter.title }}</strong>
            <p class="muted" style="margin: 6px 0 0;">{{ chapter.contentValue }}</p>
          </div>
          <span class="status-pill">{{ chapter.contentType }}</span>
        </div>
      </div>
    </article>
  </section>
</template>

<script setup>
import { onMounted, ref } from "vue";
import { useRoute } from "vue-router";
import http from "../api";

const route = useRoute();
const course = ref(null);
const chapters = ref([]);

onMounted(async () => {
  const id = route.params.id;
  course.value = await http.get(`/api/course/${id}`);
  chapters.value = await http.get("/api/chapter/list", { params: { courseId: id } });
});
</script>
