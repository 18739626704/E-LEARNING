<template>
  <section>
    <div class="section-head">
      <div>
        <p class="eyebrow">Code Problems</p>
        <h1>编程题管理</h1>
        <p class="muted">维护编程题描述、方法名、模板代码与测试用例。</p>
      </div>
      <button class="secondary" @click="resetForm">{{ form.id ? "切换为新增题目" : "新增题目" }}</button>
    </div>

    <p class="error-text" v-if="error">{{ error }}</p>
    <p class="success-text" v-if="message">{{ message }}</p>

    <article class="guide-card">
      <h3>编程题维护流程</h3>
      <p>编程题由题目、方法名、模板代码和测试用例组成。章节管理只负责把某个章节关联到这里维护好的编程题，用户提交代码后会按测试用例自动判题。</p>
      <div class="guide-steps">
        <span>1. 创建题目并填写用户需要实现的方法名</span>
        <span>2. 模板代码必须包含 public class Solution</span>
        <span>3. 打开“测试用例”，用 JSON 数组填写入参，例如 [1,2]</span>
        <span>4. 回到章节管理，把编程题章节关联到对应题目</span>
      </div>
    </article>

    <div class="admin-editor">
      <article class="card">
        <h2 class="title">{{ form.id ? "编辑编程题" : "新增编程题" }}</h2>
        <input v-model.trim="form.title" placeholder="题目名称" />
        <textarea v-model.trim="form.description" rows="4" placeholder="题目描述"></textarea>
        <div class="form-grid">
          <input v-model.trim="form.methodName" placeholder="方法名，例如 add" />
          <input v-model.number="form.sortOrder" type="number" placeholder="排序" />
        </div>
        <textarea v-model="form.templateCode" rows="8" placeholder="模板代码"></textarea>
        <div class="row-actions">
          <button class="primary" @click="saveProblem">保存题目</button>
          <button class="secondary" @click="resetForm">{{ form.id ? "取消编辑" : "重置表单" }}</button>
        </div>
      </article>

      <article class="card">
        <h2 class="title">题目列表</h2>
        <div class="admin-list">
          <div class="admin-row course-row" v-for="item in problems" :key="item.id">
            <div>
              <strong>{{ item.title }}</strong>
              <small>方法：{{ item.methodName }}</small>
            </div>
            <div class="row-actions">
              <button class="secondary" @click="editProblem(item)">编辑</button>
              <button class="secondary" @click="openCases(item)">测试用例</button>
              <button class="secondary danger" @click="deleteProblem(item)">删除</button>
            </div>
          </div>
        </div>
      </article>
    </div>

    <article class="card" v-if="currentProblem">
      <h2 class="title">测试用例：{{ currentProblem.title }}</h2>
      <div class="form-grid">
        <input v-model.trim="caseForm.inputJson" placeholder="输入 JSON，如 [1,2]" />
        <input v-model.trim="caseForm.expectedOutput" placeholder="期望输出，如 3" />
      </div>
      <div class="form-grid">
        <select v-model.number="caseForm.isSample">
          <option :value="1">样例</option>
          <option :value="0">普通</option>
        </select>
        <input v-model.number="caseForm.sortOrder" type="number" placeholder="排序" />
      </div>
      <div class="row-actions">
        <button class="primary" @click="saveCase">保存用例</button>
        <button class="secondary" @click="resetCaseForm">{{ caseForm.id ? "取消编辑" : "重置" }}</button>
      </div>
      <div class="admin-list" style="margin-top: 14px;">
        <div class="admin-row" v-for="c in cases" :key="c.id">
          <div>
            <strong>{{ c.inputJson }} => {{ c.expectedOutput }}</strong>
            <small>{{ c.isSample ? "样例" : "普通" }}</small>
          </div>
          <div class="row-actions">
            <button class="secondary" @click="editCase(c)">编辑</button>
            <button class="secondary danger" @click="deleteCase(c)">删除</button>
          </div>
        </div>
      </div>
    </article>
  </section>
</template>

<script setup>
import { onMounted, reactive, ref } from "vue";
import http from "../api";

const problems = ref([]);
const cases = ref([]);
const currentProblem = ref(null);
const error = ref("");
const message = ref("");

const form = reactive({
  id: null,
  title: "",
  description: "",
  methodName: "add",
  templateCode: "public class Solution {\n    public int add(int a, int b) {\n        return 0;\n    }\n}",
  sortOrder: 1
});

const caseForm = reactive({
  id: null,
  problemId: null,
  inputJson: "",
  expectedOutput: "",
  isSample: 1,
  sortOrder: 1
});

function resetForm() {
  Object.assign(form, {
    id: null,
    title: "",
    description: "",
    methodName: "add",
    templateCode: "public class Solution {\n    public int add(int a, int b) {\n        return 0;\n    }\n}",
    sortOrder: 1
  });
}

function resetCaseForm() {
  Object.assign(caseForm, {
    id: null,
    problemId: currentProblem.value ? currentProblem.value.id : null,
    inputJson: "",
    expectedOutput: "",
    isSample: 1,
    sortOrder: 1
  });
}

async function loadProblems() {
  problems.value = await http.get("/api/code-problem/admin/list");
}

async function saveProblem() {
  error.value = "";
  message.value = "";
  try {
    await http.post("/api/code-problem/admin/save", form);
    message.value = form.id ? "题目已更新" : "题目已新增";
    await loadProblems();
    resetForm();
  } catch (e) {
    error.value = e.message;
  }
}

function editProblem(item) {
  Object.assign(form, item);
}

async function deleteProblem(item) {
  if (!window.confirm("确认删除该编程题吗？")) {
    return;
  }
  error.value = "";
  message.value = "";
  try {
    await http.delete(`/api/code-problem/admin/${item.id}`);
    message.value = "题目已删除";
    await loadProblems();
    if (currentProblem.value && currentProblem.value.id === item.id) {
      currentProblem.value = null;
      cases.value = [];
    }
  } catch (e) {
    error.value = e.message;
  }
}

async function openCases(item) {
  currentProblem.value = item;
  resetCaseForm();
  cases.value = await http.get("/api/code-problem/test-case/list", { params: { problemId: item.id } });
}

async function saveCase() {
  if (!currentProblem.value) {
    return;
  }
  error.value = "";
  message.value = "";
  try {
    await http.post("/api/code-problem/test-case/save", caseForm);
    message.value = caseForm.id ? "用例已更新" : "用例已新增";
    await openCases(currentProblem.value);
  } catch (e) {
    error.value = e.message;
  }
}

function editCase(item) {
  Object.assign(caseForm, item);
}

async function deleteCase(item) {
  if (!window.confirm("确认删除该测试用例吗？")) {
    return;
  }
  error.value = "";
  message.value = "";
  try {
    await http.delete(`/api/code-problem/test-case/${item.id}`);
    message.value = "用例已删除";
    await openCases(currentProblem.value);
  } catch (e) {
    error.value = e.message;
  }
}

onMounted(loadProblems);
</script>
