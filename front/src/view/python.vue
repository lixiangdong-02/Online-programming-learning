<template>
  <el-container class="python-container">
    <!-- 顶部导航 -->
    <el-header class="python-header">
      <div class="header-content">
        <div class="back-btn" @click="goBack">
          <el-icon><ArrowLeft /></el-icon>
          <span>返回课程列表</span>
        </div>
        <div class="title">Python 编程练习 - 基础语法</div>
        <div class="actions">
          <el-button type="primary" @click="runCode">
            <el-icon><Play /></el-icon> 运行代码
          </el-button>
        </div>
      </div>
    </el-header>

    <!-- 主内容区：编辑器 + 结果 -->
    <el-main class="python-main">
      <el-row :gutter="20">
        <!-- 左侧代码编辑器 -->
        <el-col :span="12" class="editor-col">
          <el-card shadow="hover">
            <template v-slot:header>运行结果</template>
<!--            <div slot="header">代码编辑区</div>-->
            <div class="editor-container">
              <!-- 简易代码编辑器（实际项目中可替换为Monaco Editor） -->
              <textarea
                v-model="code"
                class="code-editor"
                placeholder="在这里编写Python代码..."
              ></textarea>
            </div>
          </el-card>
        </el-col>

        <!-- 右侧结果展示区 -->
        <el-col :span="12" class="result-col">
          <el-card shadow="hover">
            <template v-slot:header>运行结果</template>
            <div class="result-container">
              <div v-if="isRunning" class="loading">
                <el-loading-spinner></el-loading-spinner>
                <p>正在运行代码...</p>
              </div>
              <div v-else-if="result" class="output">
                <pre>{{ result }}</pre>
              </div>
              <div v-else class="empty-result">
                运行代码后，结果将显示在这里
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 底部题目说明 -->
      <el-card class="question-card" shadow="hover" style="margin-top: 20px;">
        <template v-slot:header>练习题目</template>
        <div class="question-content">
          <h3>题目：计算1到100的总和</h3>
          <p>请编写一个Python程序，计算1到100的整数之和并输出结果。</p>
          <p>提示：可以使用for循环或内置函数sum()</p>
        </div>
      </el-card>
    </el-main>
  </el-container>
</template>

<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
// import { ArrowLeft, Play } from '@element-plus/icons-vue';

// 路由实例
const router = useRouter();

// 代码和结果状态
const code = ref(`# 计算1到100的总和
total = 0
for i in range(1, 101):
    total += i
print("1到100的总和是：", total)
`);
const result = ref('');
const isRunning = ref(false);

// 返回上一页
const goBack = () => {
  router.back();
};

// 运行代码（模拟，后续对接Docker）
const runCode = () => {
  if (!code.value.trim()) {
    ElMessage.warning('请输入代码后再运行');
    return;
  }

  isRunning.value = true;
  result.value = '';

  // 模拟Docker运行环境（实际项目中替换为真实接口调用）
  setTimeout(() => {
    isRunning.value = false;
    // 这里是模拟结果，实际应从Docker容器获取真实输出
    result.value = '1到100的总和是： 5050\n\n程序执行完成！';
  }, 1500);
};
</script>

<style scoped>
.python-container {
  min-height: 100vh;
  background-color: #f5f7fa;
}

.python-header {
  background-color: #fff;
  border-bottom: 1px solid #e5e7eb;
  padding: 0 20px;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
}

.back-btn {
  display: flex;
  align-items: center;
  color: #666;
  cursor: pointer;
}

.back-btn:hover {
  color: #409eff;
}

.back-btn .el-icon {
  margin-right: 5px;
}

.title {
  font-size: 1.2rem;
  font-weight: 500;
  color: #333;
}

.actions {
  display: flex;
  gap: 10px;
}

.python-main {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
  width: 100%;
}

.editor-col, .result-col {
  height: 400px;
}

.editor-container, .result-container {
  height: calc(100% - 40px); /* 减去卡片头部高度 */
  position: relative;
}

.code-editor {
  width: 100%;
  height: 100%;
  border: none;
  background-color: #1e293b;
  color: #e2e8f0;
  padding: 15px;
  font-family: 'Consolas', 'Monaco', monospace;
  font-size: 14px;
  resize: none;
  outline: none;
  border-radius: 4px;
}

.result-container {
  background-color: #1e293b;
  border-radius: 4px;
  overflow: auto;
}

.output {
  padding: 15px;
  color: #e2e8f0;
  font-family: 'Consolas', 'Monaco', monospace;
  font-size: 14px;
}

.empty-result {
  color: #94a3b8;
  text-align: center;
  padding: 50px 0;
}

.loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #94a3b8;
}

.question-card {
  margin-top: 20px;
}

.question-content {
  line-height: 1.8;
}

.question-content h3 {
  margin-bottom: 10px;
  color: #333;
}

.question-content p {
  color: #666;
  margin-bottom: 8px;
}
</style>
