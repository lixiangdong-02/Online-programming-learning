<template>
  <div class="code-editor-container">
    <div class="editor-header">
      <h2>Python 代码编辑器</h2>
      <div class="actions">
        <button @click="runCode" :disabled="isRunning">
          {{ isRunning ? '运行中...' : '运行代码' }}
        </button>
      </div>
    </div>

    <div class="editor-wrapper">
      <textarea ref="editor" v-model="code" @keydown.tab.prevent="handleTab"></textarea>
    </div>

    <div class="output-container">
      <h3>执行结果</h3>
      <div v-if="isRunning" class="loading">代码执行中，请稍候...</div>
      <div v-else class="output">
        <pre v-if="result.output">{{ result.output }}</pre>
        <pre v-if="result.error" class="error">{{ result.error }}</pre>
        <div v-if="result.exitCode !== 0" class="exit-code">
          退出代码: {{ result.exitCode }}
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import axios from 'axios';
import { ref, reactive, onMounted } from 'vue';

export default {
  setup() {
    const editor = ref(null);
    const code = ref('print("Hello, World!")');
    const isRunning = ref(false);
    const result = reactive({
      output: '',
      error: '',
      exitCode: 0
    });

    // AI代码补全处理
    const handleTab = async (e) => {
      e.preventDefault();
      const cursorPos = editor.value.selectionStart;
      const beforeCursor = code.value.substring(0, cursorPos);

      try {
        const response = await axios.post('/api/ai/complete', {
          code: beforeCursor
        });

        const suggestion = response.data.suggestion;
        if (suggestion) {
          // 插入建议代码
          code.value = beforeCursor + suggestion + code.value.substring(cursorPos);

          // 设置光标位置
          setTimeout(() => {
            editor.value.selectionStart = cursorPos + suggestion.length;
            editor.value.selectionEnd = cursorPos + suggestion.length;
          }, 0);
        }
      } catch (error) {
        console.error('AI补全失败:', error);
      }
    };

    // 运行代码
    const runCode = async () => {
      if (!code.value.trim()) return;

      isRunning.value = true;
      result.output = '';
      result.error = '';
      result.exitCode = 0;

      try {
        const response = await axios.post('/api/execute/python', {
          code: code.value
        });

        Object.assign(result, response.data);
      } catch (error) {
        result.error = '执行失败: ' + error.message;
      } finally {
        isRunning.value = false;
      }
    };

    onMounted(() => {
      // 设置编辑器样式
      editor.value.style.fontFamily = 'monospace';
      editor.value.style.fontSize = '16px';
      editor.value.style.height = '300px';
      editor.value.style.width = '100%';
      editor.value.style.padding = '10px';
    });

    return {
      editor,
      code,
      isRunning,
      result,
      handleTab,
      runCode
    };
  }
};
</script>

<style scoped>
.code-editor-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
  font-family: Arial, sans-serif;
}

.editor-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.actions button {
  background-color: #4CAF50;
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
}

.actions button:disabled {
  background-color: #cccccc;
  cursor: not-allowed;
}

.editor-wrapper textarea {
  border: 1px solid #ddd;
  border-radius: 4px;
  background-color: #f8f8f8;
  resize: vertical;
}

.output-container {
  margin-top: 20px;
  border: 1px solid #eee;
  border-radius: 4px;
  padding: 15px;
}

.output pre {
  white-space: pre-wrap;
  background-color: #f0f0f0;
  padding: 10px;
  border-radius: 4px;
}

.error {
  color: #d32f2f;
}

.loading {
  color: #1976d2;
  font-style: italic;
}

.exit-code {
  margin-top: 10px;
  font-weight: bold;
}
</style>
