<template>
  <section v-if="isAdmin" class="screen-fit">
    <div class="hero-board">
      <article class="hero-card">
        <p class="eyebrow">Admin Console</p>
        <h1>掌控课程内容与练习资源。</h1>
        <p class="muted" style="color: #d9cbb8;">
          这里集中维护用户、课程、章节、题目和实验入口，让学习内容保持清晰可用。
        </p>
        <div class="hero-actions">
          <router-link to="/admin"><button class="primary">进入内容管理</button></router-link>
        </div>
      </article>
      <article class="card metric-card">
        <p class="eyebrow">Overview</p>
        <div class="metric-number">6</div>
        <p class="muted">用户、课程、章节、练习、编程题、算法实验六类管理入口。</p>
      </article>
    </div>
    <div class="module-grid">
      <article class="module-card is-ready">
        <div class="module-head">
          <span class="module-index">01</span>
          <span class="status-pill">已接入</span>
        </div>
        <h3>用户与权限</h3>
        <p>查看普通用户，处理封禁、解封和密码重置。</p>
      </article>
      <article class="module-card is-ready">
        <div class="module-head">
          <span class="module-index">02</span>
          <span class="status-pill">已接入</span>
        </div>
        <h3>课程与章节</h3>
        <p>维护课程基础信息，组织章节目录、文章和视频入口。</p>
      </article>
      <article class="module-card">
        <div class="module-head">
          <span class="module-index">03</span>
          <span class="status-pill muted-pill">规划中</span>
        </div>
        <h3>普通练习</h3>
        <p>配置单选、判断和简答题，形成章节后的即时反馈。</p>
      </article>
      <article class="module-card">
        <div class="module-head">
          <span class="module-index">04</span>
          <span class="status-pill muted-pill">规划中</span>
        </div>
        <h3>编程题库</h3>
        <p>维护 Java 题目、方法签名、测试用例和提交记录。</p>
      </article>
      <article class="module-card">
        <div class="module-head">
          <span class="module-index">05</span>
          <span class="status-pill muted-pill">规划中</span>
        </div>
        <h3>算法实验</h3>
        <p>管理排序、查找等可视化实验入口和默认数据。</p>
      </article>
      <article class="module-card">
        <div class="module-head">
          <span class="module-index">06</span>
          <span class="status-pill muted-pill">规划中</span>
        </div>
        <h3>学习统计</h3>
        <p>查看课程、练习、编程提交和最近学习记录。</p>
      </article>
    </div>
  </section>

  <section v-else class="screen-fit">
    <div class="hero-board">
      <article class="hero-card">
        <p class="eyebrow">Learning Center</p>
        <h1>沿着课程路径完成每一步练习。</h1>
        <p class="muted" style="color: #d9cbb8;">
          先理解章节内容，再通过练习、编程题和算法动画把知识转化为动手能力。
        </p>
        <div class="hero-actions">
          <router-link to="/courses"><button class="primary">开始课程学习</button></router-link>
          <router-link to="/algorithm-lab"><button class="secondary">打开算法实验室</button></router-link>
        </div>
      </article>
      <article class="card metric-card">
        <p class="eyebrow">Next Step</p>
        <div class="metric-number">01</div>
        <p class="muted">从课程目录进入章节，完成一次完整学习记录。</p>
      </article>
    </div>
    <div class="module-grid">
      <article class="module-card is-ready">
        <div class="module-head">
          <span class="module-index">01</span>
          <span class="status-pill">已接入</span>
        </div>
        <h3>课程学习</h3>
        <p>浏览课程目录，进入章节内容，建立学习主线。</p>
        <router-link to="/courses"><button class="secondary">查看课程</button></router-link>
      </article>
      <article class="module-card">
        <div class="module-head">
          <span class="module-index">02</span>
          <span class="status-pill muted-pill">规划中</span>
        </div>
        <h3>章节练习</h3>
        <p>通过单选、判断和简答题检查当前章节掌握情况。</p>
      </article>
      <article class="module-card is-ready">
        <div class="module-head">
          <span class="module-index">03</span>
          <span class="status-pill">已接入</span>
        </div>
        <h3>在线编程</h3>
        <p>在浏览器中提交 Java 代码，查看编译与用例反馈。</p>
        <router-link to="/code-practice"><button class="secondary">进入编程页</button></router-link>
      </article>
      <article class="module-card is-ready">
        <div class="module-head">
          <span class="module-index">04</span>
          <span class="status-pill">已接入</span>
        </div>
        <h3>算法实验室</h3>
        <p>观察排序、查找过程中的比较、交换和指针移动。</p>
        <router-link to="/algorithm-lab"><button class="secondary">进入实验室</button></router-link>
      </article>
      <article class="module-card">
        <div class="module-head">
          <span class="module-index">05</span>
          <span class="status-pill muted-pill">规划中</span>
        </div>
        <h3>学习进度</h3>
        <p>汇总已学课程、完成章节、练习次数和编程通过数。</p>
      </article>
      <article class="module-card">
        <div class="module-head">
          <span class="module-index">06</span>
          <span class="status-pill muted-pill">规划中</span>
        </div>
        <h3>最近学习</h3>
        <p>快速回到上次浏览的章节、题目或算法实验。</p>
      </article>
    </div>
  </section>
</template>

<script setup>
import { computed } from "vue";
import { getCurrentUser } from "../auth";

const user = getCurrentUser();
const isAdmin = computed(() => user && user.role === "ADMIN");
</script>
