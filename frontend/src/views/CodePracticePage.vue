<template>
  <section class="grid grid-2">
    <article class="card">
      <h2 class="title">在线 Java 编程</h2>
      <p>题目：实现 <code>Solution#add(int a, int b)</code>，返回两个整数之和。</p>
      <p style="color: #7a5a37;">小屏可浏览，建议使用 PC 获得最佳体验。</p>
      <textarea v-model="code" rows="18"></textarea>
      <button class="primary" @click="runCode">运行判题</button>
      <p class="error-text" v-if="error">{{ error }}</p>
    </article>
    <article class="card">
      <h3 class="title">运行结果</h3>
      <p v-if="!result">还没有运行记录。</p>
      <template v-else>
        <p>是否通过：{{ result.passed ? "通过" : "未通过" }}</p>
        <p>通过数：{{ result.passCount }}/{{ result.total }}</p>
        <p>耗时：{{ result.costMs }} ms</p>
        <div v-for="(item, idx) in result.cases" :key="idx" style="margin-bottom: 10px;">
          <strong>Case {{ idx + 1 }}</strong>
          <div>输入：{{ item.input.join(", ") }}</div>
          <div>期望：{{ item.expected }}，实际：{{ item.actual }}</div>
          <div>结果：{{ item.pass ? "✅" : "❌" }}</div>
        </div>
      </template>
    </article>
  </section>
</template>

<script setup>
import { ref } from "vue";
import http from "../api";

const code = ref(`public class Solution {
    public int add(int a, int b) {
        return a + b;
    }
}`);
const error = ref("");
const result = ref(null);

async function runCode() {
  error.value = "";
  result.value = null;
  try {
    result.value = await http.post("/api/code/run-demo", { sourceCode: code.value });
  } catch (e) {
    error.value = e.message;
  }
}
</script>
