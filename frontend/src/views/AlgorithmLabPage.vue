<template>
  <section class="grid grid-2">
    <article class="card">
      <h2 class="title">算法可视化实验室</h2>
      <p style="color: #7a5a37;">当前实现：冒泡排序。小屏可浏览，建议使用 PC 获得最佳体验。</p>
      <div style="display: flex; gap: 8px; flex-wrap: wrap; margin-bottom: 12px;">
        <button class="secondary" @click="randomize">随机数据</button>
        <button class="primary" @click="start" :disabled="running">开始</button>
        <button class="secondary" @click="pause" :disabled="!running">暂停</button>
        <button class="secondary" @click="nextStep">下一步</button>
        <button class="secondary" @click="reset">重置</button>
      </div>
      <label>速度（毫秒）：{{ speed }}</label>
      <input type="range" min="100" max="1200" step="100" v-model.number="speed" />
      <div style="display: flex; align-items: flex-end; gap: 6px; height: 220px; margin-top: 16px;">
        <div
          v-for="(num, idx) in arr"
          :key="idx"
          :style="barStyle(num, idx)"
          :title="String(num)"
        />
      </div>
    </article>
    <article class="card">
      <h3 class="title">步骤说明</h3>
      <p>{{ message }}</p>
      <pre style="white-space: pre-wrap;">for i = 0 to n-1
  for j = 0 to n-1-i
    if arr[j] > arr[j+1]
      swap(arr[j], arr[j+1])</pre>
    </article>
  </section>
</template>

<script setup>
import { onBeforeUnmount, ref } from "vue";

const arr = ref([]);
const original = ref([]);
const i = ref(0);
const j = ref(0);
const running = ref(false);
const speed = ref(500);
const message = ref("点击“随机数据”并开始。");
let timer = null;

randomize();

function randomize() {
  stopTimer();
  const values = Array.from({ length: 12 }, () => Math.floor(Math.random() * 90) + 10);
  arr.value = values;
  original.value = [...values];
  i.value = 0;
  j.value = 0;
  message.value = "数据已生成，准备开始冒泡排序。";
}

function start() {
  if (running.value) {
    return;
  }
  running.value = true;
  tick();
}

function tick() {
  if (!running.value) {
    return;
  }
  const done = stepOnce();
  if (done) {
    running.value = false;
    return;
  }
  timer = setTimeout(tick, speed.value);
}

function pause() {
  running.value = false;
  stopTimer();
}

function nextStep() {
  pause();
  stepOnce();
}

function stepOnce() {
  const n = arr.value.length;
  if (i.value >= n - 1) {
    message.value = "排序完成。";
    return true;
  }
  if (j.value >= n - 1 - i.value) {
    i.value += 1;
    j.value = 0;
    message.value = `第 ${i.value} 轮完成，进入下一轮。`;
    return false;
  }
  const a = arr.value[j.value];
  const b = arr.value[j.value + 1];
  if (a > b) {
    arr.value[j.value] = b;
    arr.value[j.value + 1] = a;
    message.value = `比较 ${a} 和 ${b}，发生交换。`;
  } else {
    message.value = `比较 ${a} 和 ${b}，无需交换。`;
  }
  j.value += 1;
  return false;
}

function reset() {
  pause();
  arr.value = [...original.value];
  i.value = 0;
  j.value = 0;
  message.value = "已重置到初始数组。";
}

function barStyle(num, idx) {
  const active = idx === j.value || idx === j.value + 1;
  return {
    width: "24px",
    height: `${num * 2}px`,
    background: active ? "#b93b29" : "#1e2a39",
    borderRadius: "8px 8px 0 0"
  };
}

function stopTimer() {
  if (timer) {
    clearTimeout(timer);
    timer = null;
  }
}

onBeforeUnmount(() => {
  stopTimer();
});
</script>
