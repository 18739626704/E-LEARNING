<template>
  <section>
    <div class="hero-board">
      <article class="hero-card">
        <p class="eyebrow">Management</p>
        <h1>管理总览</h1>
        <p class="muted" style="color: #d9cbb8;">从这里进入不同管理模块，保持用户、课程、题库和学习数据的结构清晰。</p>
        <div class="hero-actions">
          <router-link to="/admin/users"><button class="primary">用户管理</button></router-link>
          <router-link to="/admin/courses"><button class="secondary">课程管理</button></router-link>
        </div>
      </article>
      <article class="card metric-card">
        <p class="eyebrow">Modules</p>
        <div class="metric-number">6</div>
        <p class="muted">用户、课程、章节、练习、编程题、统计。</p>
      </article>
    </div>

    <div class="module-grid">
      <router-link to="/admin/users" class="module-link">
        <article class="module-card is-ready">
          <div class="module-head">
            <span class="module-index">01</span>
            <span class="status-pill">可操作</span>
          </div>
          <h3>用户管理</h3>
          <p>查看用户、封禁/解封、重置密码。</p>
        </article>
      </router-link>
      <router-link to="/admin/courses" class="module-link">
        <article class="module-card is-ready">
          <div class="module-head">
            <span class="module-index">02</span>
            <span class="status-pill">可操作</span>
          </div>
          <h3>课程管理</h3>
          <p>新增、编辑、发布/下架、删除课程。</p>
        </article>
      </router-link>
      <article class="module-card">
        <div class="module-head">
          <span class="module-index">03</span>
          <span class="status-pill muted-pill">规划中</span>
        </div>
        <h3>章节内容</h3>
        <p>维护章节排序、文章、视频和学习入口。</p>
      </article>
      <article class="module-card">
        <div class="module-head">
          <span class="module-index">04</span>
          <span class="status-pill muted-pill">规划中</span>
        </div>
        <h3>普通练习</h3>
        <p>管理单选、判断和简答题。</p>
      </article>
      <article class="module-card">
        <div class="module-head">
          <span class="module-index">05</span>
          <span class="status-pill muted-pill">规划中</span>
        </div>
        <h3>编程题库</h3>
        <p>配置 Java 题目、测试用例和提交记录。</p>
      </article>
      <article class="module-card">
        <div class="module-head">
          <span class="module-index">06</span>
          <span class="status-pill muted-pill">规划中</span>
        </div>
        <h3>学习统计</h3>
        <p>查看用户学习进度和最近学习记录。</p>
      </article>
    </div>
  </section>
</template>
