<template>
  <div class="app-container">
    <!-- 顶部导航栏 -->
    <header class="app-header">
      <div class="header-content">
        <h1 class="logo">MySQLCoder</h1>
        <div class="header-right">
          <div class="current-time">{{ currentTime }}</div>
          <button class="logout-btn" @click="logout">退出</button>
        </div>
      </div>
    </header>

    <div class="main-content">
      <!-- 左侧题目区域 -->
      <div class="problem-panel">
        <div class="problem-header">
          <h2>题目列表</h2>
          <select v-model="selectedProblemId" class="problem-select" @change="onProblemChange">
            <option v-for="problem in problems" :key="problem.id" :value="problem.id">
              {{ problem.title }}
            </option>
          </select>
        </div>

        <div class="problem-content">
          <h3 class="problem-title">{{ currentProblem?.title || '请选择题目' }}</h3>
          <div class="problem-description">
            <p>{{ currentProblem?.description || '题目描述将显示在这里' }}</p>

            <div class="example-section" v-if="currentProblem?.example">
              <h4>示例：</h4>
              <pre class="example-code">{{ currentProblem.example }}</pre>
            </div>

            <div class="constraints" v-if="currentProblem?.constraints">
              <h4>限制条件：</h4>
              <ul>
                <li v-for="(constraint, index) in currentProblem.constraints" :key="index">
                  {{ constraint }}
                </li>
              </ul>
            </div>

            <div class="tables-section" v-if="currentProblem?.tables">
              <h4>数据表结构：</h4>
              <div v-for="(table, tableName) in currentProblem.tables" :key="tableName" class="table-structure">
                <h5>{{ tableName }}</h5>
                <pre>{{ table }}</pre>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧主编辑区 -->
      <div class="editor-panel">
        <!-- SQL编辑器 -->
        <div class="code-editor">
          <div class="editor-header">
            <h3>SQL编辑器</h3>
            <button
              @click="runCode"
              :disabled="isRunning"
              class="run-btn"
            >
              <span v-if="isRunning">
                <i class="fas fa-spinner fa-spin"></i> 执行中...
              </span>
              <span v-else>
                <i class="fas fa-play"></i> 执行SQL
              </span>
            </button>
          </div>

          <div class="editor-wrapper">
            <textarea
              ref="editor"
              v-model="code"
              @keydown.tab.prevent="handleTab"
              placeholder="在此输入您的SQL语句..."
            ></textarea>
          </div>
        </div>

        <!-- 输出和AI区域 -->
        <div class="output-ai-container">
          <!-- 执行结果 -->
          <div class="output-section">
            <div class="section-header">
              <h3>执行结果</h3>
              <div class="score-badge" v-if="score !== null">
                得分: <span :class="scoreClass">{{ score }}%</span>
              </div>
            </div>

            <div class="output-content">
              <div v-if="isRunning" class="loading-message">
                <i class="fas fa-spinner fa-spin"></i> SQL执行中，请稍候...
              </div>

              <div v-else class="result-output">
                <div v-if="result.table" class="result-table">
                  <table>
                    <thead>
                    <tr>
                      <th v-for="column in result.columns" :key="column">{{ column }}</th>
                    </tr>
                    </thead>
                    <tbody>
                    <tr v-for="(row, index) in result.table" :key="index">
                      <td v-for="(value, colIndex) in row" :key="colIndex">{{ value }}</td>
                    </tr>
                    </tbody>
                  </table>
                </div>
                <pre v-if="result.message" class="output-text">{{ result.message }}</pre>
                <pre v-if="result.error" class="error-text">{{ result.error }}</pre>
                <div v-if="result.affectedRows !== undefined" class="affected-rows">
                  <i class="fas fa-info-circle"></i> 影响行数: {{ result.affectedRows }}
                </div>
              </div>
            </div>
          </div>

          <!-- AI功能区 -->
          <div class="ai-section">
            <div class="section-header">
              <h3>AI助手</h3>
              <div class="ai-actions">
                <button @click="analyzeCode" :disabled="isAnalyzing" class="ai-btn">
                  <span v-if="isAnalyzing">
                    <i class="fas fa-spinner fa-spin"></i> 分析中...
                  </span>
                  <span v-else>
                    <i class="fas fa-search"></i> 代码分析
                  </span>
                </button>
                <button @click="requestHint" :disabled="isHintLoading" class="ai-btn">
                  <span v-if="isHintLoading">
                    <i class="fas fa-spinner fa-spin"></i> 生成中...
                  </span>
                  <span v-else>
                    <i class="fas fa-lightbulb"></i> 获取提示
                  </span>
                </button>
              </div>
            </div>

            <div class="ai-content">
              <div v-if="aiResponse" class="ai-message">
                <div class="ai-message-header">
                  <i class="fas fa-robot"></i>
                  <span>AI建议</span>
                </div>
                <div class="ai-message-content">
                  {{ aiResponse }}
                </div>
              </div>

              <div v-else class="ai-placeholder">
                <i class="fas fa-comment-dots"></i>
                <p>点击上方按钮获取AI帮助</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios';
import { ref, reactive, onMounted, computed } from 'vue';
import router from '@/router/index.js'

export default {
  setup() {
    // 编辑器相关
    const editor = ref(null);
    const code = ref('-- 请在此处编写您的SQL代码\nSELECT "Hello, World!";');
    const isRunning = ref(false);
    const result = reactive({
      table: null,       // 查询结果表格数据
      columns: [],       // 结果列名
      message: '',       // 执行信息
      error: '',         // 错误信息
      affectedRows: null // 影响的行数
    });

    // 题目相关 (MySQL版本)
    const problems = ref([
      {
        id: 1,
        title: "查询用户信息",
        description: "编写一条SQL查询，从users表中获取所有年龄大于18岁的用户，显示id、username和email字段，并按年龄降序排列。",
        example: "输入: 无\n输出: 符合条件的用户记录列表",
        constraints: ["只返回年龄大于18岁的用户", "结果按年龄降序排列"],
        tables: {
          "users": "id INT, username VARCHAR(50), email VARCHAR(100), age INT, created_at DATETIME"
        },
        initialCode: '-- 编写SQL查询\n-- 从users表中获取所有年龄大于18岁的用户\n-- 显示id、username和email字段\n-- 按年龄降序排列\n\n'
      },
      {
        id: 2,
        title: "统计订单金额",
        description: "编写一条SQL查询，统计每个用户的订单总金额，显示用户ID、用户名和总金额，并将总金额命名为total_amount。",
        example: "输入: 无\n输出: 每个用户的订单总金额统计",
        constraints: ["需要关联users和orders表", "总金额为0的用户也需要显示", "结果按总金额降序排列"],
        tables: {
          "users": "id INT, username VARCHAR(50)",
          "orders": "id INT, user_id INT, amount DECIMAL(10,2), order_date DATE"
        },
        initialCode: '-- 编写SQL查询\n-- 统计每个用户的订单总金额\n-- 显示用户ID、用户名和总金额(total_amount)\n-- 关联users和orders表\n\n'
      }
    ]);
    const selectedProblemId = ref(1);
    const currentProblem = computed(() => {
      return problems.value.find(p => p.id === selectedProblemId.value);
    });

    // 切换题目时更新代码
    const onProblemChange = () => {
      const problem = currentProblem.value;
      if (problem && problem.initialCode) {
        code.value = problem.initialCode;
      }
    };

    // AI相关
    const aiResponse = ref('');
    const isAnalyzing = ref(false);
    const isHintLoading = ref(false);
    const score = ref(null);

    // 用户界面相关
    const currentTime = ref('');

    // 更新时间
    const updateTime = () => {
      const now = new Date();
      currentTime.value = now.toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit',
        hour12: false
      });
    };

    // 初始化
    onMounted(() => {
      // 设置编辑器样式
      if (editor.value) {
        editor.value.style.fontFamily = '"Fira Code", monospace';
        editor.value.style.fontSize = '15px';
        editor.value.style.lineHeight = '1.6';
        editor.value.style.height = '100%';
        editor.value.style.width = '100%';
        editor.value.style.padding = '15px';
        editor.value.style.border = 'none';
        editor.value.style.resize = 'none';
        editor.value.style.backgroundColor = '#1e1e1e';
        editor.value.style.color = '#d4d4d4';
      }

      // 启动时钟
      updateTime();
      setInterval(updateTime, 1000);

      // 初始加载题目代码
      onProblemChange();
    });

    // 计算得分样式
    const scoreClass = computed(() => {
      if (score.value >= 80) return 'high-score';
      if (score.value >= 50) return 'medium-score';
      return 'low-score';
    });

    // 退出登录
    const logout = () => {
      router.push("/home");
    };

    // AI代码补全
    const handleTab = async (e) => {
      e.preventDefault();
      const cursorPos = editor.value.selectionStart;
      const beforeCursor = code.value.substring(0, cursorPos);

      try {
        // 调用SQL代码补全API
        const response = await axios.post('/api/ai/mysql/complete', {
          code: beforeCursor,
          problemId: selectedProblemId.value
        });

        const suggestion = response.data.suggestion;
        if (suggestion) {
          code.value = beforeCursor + suggestion + code.value.substring(cursorPos);

          setTimeout(() => {
            editor.value.selectionStart = cursorPos + suggestion.length;
            editor.value.selectionEnd = cursorPos + suggestion.length;
          }, 0);
        }
      } catch (error) {
        console.error('AI补全失败:', error);
        aiResponse.value = 'AI补全服务暂时不可用，请稍后再试。';
      }
    };

    // 执行SQL
    const runCode = async () => {
      if (!code.value.trim()) return;

      isRunning.value = true;
      result.table = null;
      result.columns = [];
      result.message = '';
      result.error = '';
      result.affectedRows = null;
      score.value = null;

      try {
        // 调用SQL执行API
        const response = await axios.post('/api/execute/mysql', {
          code: code.value,
          problemId: selectedProblemId.value
        });

        Object.assign(result, response.data);

        // 如果有评分功能
        if (response.data.score !== undefined) {
          score.value = response.data.score;
        }
      } catch (error) {
        result.error = '执行失败: ' + error.message;
      } finally {
        isRunning.value = false;
      }
    };

    // AI分析代码
    const analyzeCode = async () => {
      if (!code.value.trim()) return;

      isAnalyzing.value = true;
      aiResponse.value = '';

      try {
        // 调用SQL代码分析API
        const response = await axios.post('/api/ai/mysql/analyze', {
          code: code.value,
          problemId: selectedProblemId.value
        });

        aiResponse.value = response.data.analysis || 'AI分析完成，但没有返回具体建议。';
      } catch (error) {
        aiResponse.value = 'AI分析服务暂时不可用，请稍后再试。';
      } finally {
        isAnalyzing.value = false;
      }
    };

    // 获取提示
    const requestHint = async () => {
      isHintLoading.value = true;
      aiResponse.value = '';

      try {
        // 调用SQL题目提示API
        const response = await axios.post('/api/ai/mysql/hint', {
          problemId: selectedProblemId.value,
          currentCode: code.value
        });

        aiResponse.value = response.data.hint || 'AI没有提供具体提示。';
      } catch (error) {
        aiResponse.value = '获取提示服务暂时不可用，请稍后再试。';
      } finally {
        isHintLoading.value = false;
      }
    };

    return {
      editor,
      code,
      isRunning,
      result,
      score,
      scoreClass,
      problems,
      selectedProblemId,
      currentProblem,
      aiResponse,
      isAnalyzing,
      isHintLoading,
      currentTime,
      logout,
      handleTab,
      runCode,
      analyzeCode,
      requestHint,
      onProblemChange
    };
  }
};
</script>

<style scoped>
/* 基础样式 - 与Java版本共享大部分样式 */
:root {
  --primary-color: #4285f4;
  --success-color: #34a853;
  --warning-color: #fbbc05;
  --danger-color: #ea4335;
  --dark-bg: #1e1e1e;
  --light-bg: #f8f9fa;
  --border-color: #dee2e6;
  --text-color: #212529;
  --text-light: #6c757d;
}

* {
  box-sizing: border-box;
  margin: 0;
  padding: 0;
}

body {
  font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
  line-height: 1.6;
  color: var(--text-color);
  min-height: 100vh;
  overflow-x: hidden;
}

/* 应用容器 */
.app-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background-color: #f5f5f5;
}

/* 顶部导航栏 */
.app-header {
  background-color: #00758f; /* MySQL特色蓝色 */
  color: white;
  padding: 0.8rem 1.5rem;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  max-width: 1200px;
  margin: 0 auto;
}

.logo {
  font-size: 1.5rem;
  font-weight: bold;
  color: white;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 1.5rem;
}

.current-time {
  font-size: 0.9rem;
  color: #ecf0f1;
}

.logout-btn {
  background-color: var(--danger-color);
  color: white;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.9rem;
  transition: background-color 0.2s;
}

.logout-btn:hover {
  background-color: #d33426;
}

/* 主内容区 */
.main-content {
  display: flex;
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
  padding: 1rem;
  gap: 1rem;
  padding-bottom: 3rem;
}

/* 左侧题目面板 */
.problem-panel {
  flex: 0 0 350px;
  display: flex;
  flex-direction: column;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  overflow: hidden;
  height: fit-content;
  max-height: calc(100vh - 100px);
}

.problem-header {
  padding: 1rem;
  border-bottom: 1px solid var(--border-color);
  background-color: #f8f9fa;
}

.problem-select {
  width: 100%;
  padding: 0.5rem;
  margin-top: 0.5rem;
  border: 1px solid var(--border-color);
  border-radius: 4px;
  font-size: 0.9rem;
}

.problem-content {
  flex: 1;
  padding: 1rem;
  overflow-y: auto;
  max-height: 600px;
}

.problem-title {
  margin-bottom: 1rem;
  color: #00758f; /* MySQL特色蓝色 */
}

.problem-description {
  line-height: 1.6;
}

/* 新增：数据表结构样式 */
.tables-section {
  margin-top: 1.5rem;
}

.tables-section h4 {
  margin-bottom: 0.5rem;
  color: var(--text-light);
}

.table-structure {
  margin-bottom: 1rem;
  padding: 0.8rem;
  background-color: #f8f9fa;
  border-radius: 6px;
}

.table-structure h5 {
  margin-bottom: 0.5rem;
  color: #00758f;
}

.table-structure pre {
  font-family: 'Courier New', Courier, monospace;
  font-size: 0.9rem;
  white-space: pre-wrap;
}

.example-section {
  margin: 1.5rem 0;
  padding: 1rem;
  background-color: #f8f9fa;
  border-radius: 6px;
}

.example-section h4 {
  margin-bottom: 0.5rem;
  color: var(--text-light);
}

.example-code {
  white-space: pre-wrap;
  font-family: 'Courier New', Courier, monospace;
  background-color: #e9ecef;
  padding: 0.5rem;
  border-radius: 4px;
  font-size: 0.9rem;
  overflow-x: auto;
}

.constraints {
  margin-top: 1.5rem;
}

.constraints h4 {
  margin-bottom: 0.5rem;
  color: var(--text-light);
}

.constraints ul {
  padding-left: 1.5rem;
}

.constraints li {
  margin-bottom: 0.3rem;
}

/* 右侧编辑区 */
.editor-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.code-editor {
  flex: 0 0 400px;
  display: flex;
  flex-direction: column;
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  overflow: hidden;
}

.editor-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0.8rem 1rem;
  border-bottom: 1px solid var(--border-color);
  background-color: #f8f9fa;
}

.run-btn {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  background-color: #00758f; /* MySQL特色蓝色 */
  color: white;
  border: none;
  padding: 0.5rem 1rem;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.9rem;
  transition: background-color 0.2s;
}

.run-btn:disabled {
  background-color: #95a5a6;
  cursor: not-allowed;
}

.run-btn:hover:not(:disabled) {
  background-color: #005f73;
}

.editor-wrapper {
  flex: 1;
  position: relative;
  overflow: hidden;
}

.editor-wrapper textarea {
  width: 100%;
  height: 100%;
  font-family: 'Fira Code', monospace;
  font-size: 15px;
  line-height: 1.6;
  padding: 15px;
  border: none;
  resize: none;
  outline: none;
  background-color: var(--dark-bg);
  color: #d4d4d4;
  overflow: auto;
}

/* 输出和AI区域 */
.output-ai-container {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.output-section, .ai-section {
  background-color: white;
  border-radius: 8px;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.05);
  overflow: hidden;
  flex: 0 0 300px;
  display: flex;
  flex-direction: column;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0.8rem 1rem;
  border-bottom: 1px solid var(--border-color);
  background-color: #f8f9fa;
}

.score-badge {
  font-size: 0.9rem;
}

.high-score {
  color: var(--success-color);
  font-weight: bold;
}

.medium-score {
  color: var(--warning-color);
  font-weight: bold;
}

.low-score {
  color: var(--danger-color);
  font-weight: bold;
}

.ai-actions {
  display: flex;
  gap: 0.5rem;
}

.ai-btn {
  display: flex;
  align-items: center;
  gap: 0.3rem;
  background-color: #00758f; /* MySQL特色蓝色 */
  color: white;
  border: none;
  padding: 0.4rem 0.8rem;
  border-radius: 4px;
  cursor: pointer;
  font-size: 0.85rem;
  transition: background-color 0.2s;
}

.ai-btn:disabled {
  background-color: #95a5a6;
  cursor: not-allowed;
}

.ai-btn:hover:not(:disabled) {
  background-color: #005f73;
}

/* 输出内容 - 新增表格样式 */
.output-content, .ai-content {
  padding: 1rem;
  flex: 1;
  overflow-y: auto;
}

.result-table {
  width: 100%;
  border-collapse: collapse;
  margin-bottom: 1rem;
  font-size: 0.9rem;
}

.result-table th,
.result-table td {
  padding: 0.5rem;
  border: 1px solid #ddd;
  text-align: left;
}

.result-table th {
  background-color: #f2f2f2;
  font-weight: bold;
}

.result-table tr:nth-child(even) {
  background-color: #f9f9f9;
}

.affected-rows {
  display: flex;
  align-items: center;
  gap: 0.3rem;
  font-size: 0.85rem;
  color: var(--text-light);
  margin-top: 0.5rem;
}

.loading-message {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: var(--text-light);
  font-style: italic;
}

.result-output {
  font-family: 'Courier New', Courier, monospace;
}

.output-text {
  white-space: pre-wrap;
  margin-bottom: 0.5rem;
  padding: 0.5rem;
  background-color: #f8f9fa;
  border-radius: 4px;
  overflow-x: auto;
}

.error-text {
  white-space: pre-wrap;
  color: var(--danger-color);
  margin-bottom: 0.5rem;
  padding: 0.5rem;
  background-color: #fef2f2;
  border-radius: 4px;
  overflow-x: auto;
}

/* AI消息 */
.ai-message {
  background-color: #e6f4f1; /* 与MySQL主题协调的浅蓝绿色 */
  border-radius: 6px;
  padding: 1rem;
}

.ai-message-header {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 0.5rem;
  color: #00758f; /* MySQL特色蓝色 */
  font-weight: bold;
}

.ai-message-content {
  line-height: 1.6;
  white-space: pre-wrap;
}

.ai-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 2rem;
  color: var(--text-light);
  text-align: center;
}

.ai-placeholder i {
  font-size: 2rem;
  margin-bottom: 1rem;
  color: #bdc3c7;
}

/* 响应式设计 */
@media (max-width: 992px) {
  .main-content {
    flex-direction: column;
  }

  .problem-panel {
    flex: 0 0 auto;
    max-height: 400px;
    width: 100%;
  }

  .code-editor, .output-section, .ai-section {
    flex: 0 0 300px;
  }
}

/* 字体图标 */
.fas {
  font-size: 0.9em;
}
</style>
