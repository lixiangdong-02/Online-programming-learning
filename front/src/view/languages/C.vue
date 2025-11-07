<template>
  <div class="app-container">
    <!-- 顶部导航栏 -->
    <header class="app-header">
      <div class="header-content">
        <h1 class="logo">CCoder</h1>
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
          </div>
        </div>
      </div>

      <!-- 右侧主编辑区 -->
      <div class="editor-panel">
        <!-- 代码编辑器 -->
        <div class="code-editor">
          <div class="editor-header">
            <h3>代码编辑器</h3>
            <button
              @click="runCode"
              :disabled="isRunning"
              class="run-btn"
            >
              <span v-if="isRunning">
                <i class="fas fa-spinner fa-spin"></i> 编译运行中...
              </span>
              <span v-else>
                <i class="fas fa-play"></i> 编译运行
              </span>
            </button>
          </div>

          <div class="editor-wrapper">
            <textarea
              ref="editor"
              v-model="code"
              @keydown.tab.prevent="handleTab"
              placeholder="在此输入您的C代码..."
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
                <i class="fas fa-spinner fa-spin"></i> 代码编译运行中，请稍候...
              </div>

              <div v-else class="result-output">
                <pre v-if="result.compileOutput" class="compile-output">{{ result.compileOutput }}</pre>
                <pre v-if="result.output" class="output-text">{{ result.output }}</pre>
                <pre v-if="result.error" class="error-text">{{ result.error }}</pre>
                <div v-if="result.exitCode !== 0" class="exit-code">
                  <i class="fas fa-info-circle"></i> 退出代码: {{ result.exitCode }}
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
    const code = ref('// 请在此处编写您的C代码\n#include <stdio.h>\n\nint main() {\n    printf("Hello, World!\\n");\n    return 0;\n}');
    const isRunning = ref(false);
    const result = reactive({
      compileOutput: '',  // 编译输出信息
      output: '',         // 运行输出结果
      error: '',          // 错误信息
      exitCode: 0         // 退出代码
    });

    // 题目相关 (C版本)
    const problems = ref([
      {
        id: 1,
        title: "两数之和",
        description: "编写一个程序，接收两个整数参数并输出它们的和。",
        example: "输入: 3 5\n输出: 8",
        constraints: ["输入保证为有效整数", "不使用+运算符"],
        initialCode: '#include <stdio.h>\n\nint addNumbers(int a, int b) {\n    // 在这里编写你的代码\n    return 0;\n}\n\nint main() {\n    // 示例调用\n    printf("%d\\n", addNumbers(3, 5));\n    return 0;\n}'
      },
      {
        id: 2,
        title: "斐波那契数列",
        description: "编写一个程序，生成斐波那契数列的前n项并打印。",
        example: "输入: 5\n输出: 0 1 1 2 3",
        constraints: ["n > 0", "时间复杂度O(n)"],
        initialCode: '#include <stdio.h>\n\nvoid printFibonacci(int n) {\n    // 在这里编写你的代码\n}\n\nint main() {\n    // 示例调用\n    printFibonacci(5);\n    return 0;\n}'
      },
      {
        id: 3,
        title: "字符串反转",
        description: "编写一个程序，实现字符串的反转功能。",
        example: "输入: hello\n输出: olleh",
        constraints: ["字符串长度不超过1000", "只包含ASCII字符"],
        initialCode: '#include <stdio.h>\n#include <string.h>\n\nvoid reverseString(char *str) {\n    // 在这里编写你的代码\n}\n\nint main() {\n    char str[] = "hello";\n    reverseString(str);\n    printf("%s\\n", str);\n    return 0;\n}'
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
        // 调用C代码补全API
        const response = await axios.post('/api/ai/c/complete', {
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

    // 运行代码（C需要先编译再运行）
    const runCode = async () => {
      if (!code.value.trim()) return;

      isRunning.value = true;
      result.compileOutput = '';
      result.output = '';
      result.error = '';
      result.exitCode = 0;
      score.value = null;

      try {
        // 调用C编译运行API
        const response = await axios.post('/api/execute/c', {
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
        // 调用C代码分析API
        const response = await axios.post('/api/ai/c/analyze', {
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
        // 调用C题目提示API
        const response = await axios.post('/api/ai/c/hint', {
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
/* 基础样式 */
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
  overflow-x: hidden; /* 只隐藏水平滚动，允许垂直滚动 */
}

/* 应用容器 */
.app-container {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background-color: #f5f5f5;
}

/* 顶部导航栏 - 固定定位，不随页面滚动 */
.app-header {
  background-color: #3b82f6;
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

/* 主内容区 - 允许页面滚动 */
.main-content {
  display: flex;
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
  padding: 1rem;
  gap: 1rem;
  padding-bottom: 3rem; /* 底部留出空间 */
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
  height: fit-content; /* 适应内容高度 */
  max-height: calc(100vh - 100px); /* 最大高度不超过视口 */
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
  overflow-y: auto; /* 题目内容超出时可滚动 */
  max-height: 600px; /* 限制最大高度 */
}

.problem-title {
  margin-bottom: 1rem;
  color: var(--primary-color);
}

.problem-description {
  line-height: 1.6;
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
  overflow-x: auto; /* 示例代码过长时横向滚动 */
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
  flex: 0 0 400px; /* 固定高度 */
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
  background-color: var(--success-color);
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
  background-color: #2d995b;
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
  overflow: auto; /* 代码编辑器内容过多时可滚动 */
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
  flex: 0 0 300px; /* 固定高度 */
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
  background-color: var(--primary-color);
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
  background-color: #357abd;
}

/* 输出内容 */
.output-content, .ai-content {
  padding: 1rem;
  flex: 1;
  overflow-y: auto; /* 输出内容过多时可滚动 */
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

.compile-output {
  white-space: pre-wrap;
  margin-bottom: 0.5rem;
  padding: 0.5rem;
  background-color: #f1f3f5;
  border-radius: 4px;
  font-size: 0.9rem;
  overflow-x: auto;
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

.exit-code {
  display: flex;
  align-items: center;
  gap: 0.3rem;
  font-size: 0.85rem;
  color: var(--text-light);
}

/* AI消息 */
.ai-message {
  background-color: #f0f7ff;
  border-radius: 6px;
  padding: 1rem;
}

.ai-message-header {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  margin-bottom: 0.5rem;
  color: var(--primary-color);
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
