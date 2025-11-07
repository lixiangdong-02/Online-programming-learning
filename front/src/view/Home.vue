<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router'; // 导入路由
// import axios from 'axios';
import {
  ElButton,
  ElCard,
  ElCol,
  ElContainer,
  ElFooter,
  ElHeader,
  ElIcon,
  ElMain,
  ElRow,
  ElSpace
} from 'element-plus';
import {
  MagicStick,
  Opportunity,
  Collection,
  Connection
} from '@element-plus/icons-vue';

// 编程语言数据
const languages = [
  { name: 'Python', icon: '🐍', color: '#3b82f6' },
  { name: 'JavaScript', icon: '📜', color: '#f59e0b' },
  { name: 'Java', icon: '☕', color: '#ef4444' },
  { name: 'C++', icon: '➕', color: '#8b5cf6' },
  { name: 'C', icon: '🔧', color: '#af0ae3' },
  { name: 'Go', icon: '🚀', color: '#06b6d4' },
  { name: 'Mysql',icon: '🐬',color: '#26f109' }
];

// 特点数据
const features = [
  {
    title: '结构化课程',
    description: '精心设计的课程体系，从基础到高级，循序渐进地帮助您掌握编程技能。',
    icon: Collection,
    color: '#3b82f6'
  },
  {
    title: '实践项目',
    description: '通过实际项目练习巩固所学知识，构建可展示的作品集，提升就业竞争力。',
    icon: Opportunity,
    color: '#10b981'
  },
  {
    title: '社区支持',
    description: '加入活跃的开发者社区，提问、分享、协作，加速您的学习进程。',
    icon: Connection,
    color: '#8b5cf6'
  }
];
const router = useRouter();

// 选择语言
const selectedLanguage = ref(null);
const selectLanguage = (language) => {
  selectedLanguage.value = language;
  console.log(`Selected ${language.name}`);
  // 跳转路由
  switch (language.name) {
    case "Python":
      router.push("/python");
      break;
    case "Java":
      router.push("/Java");
      break;
    case "Mysql":
      router.push("/Mysql")
      break;
    case "C":
      router.push("/C")
      break;
    case "Go":
      router.push("/Go")
      break;
    case "C++":
      router.push("/cplus")
      break;
    default:
    // default case code here (optional)
  }
};

// 获取数据示例
// const fetchData = async () => {
//   try {
//     const response = await axios.get('/api/data');
//     console.log(response.data);
//   } catch (error) {
//     console.error('Error fetching data:', error);
//   }
// };
</script>

<template>
  <el-container class="home-container">
    <!-- 头部导航栏 -->
    <el-header class="header">
      <div class="header-content">
        <div class="logo">
          <el-icon :size="30" color="#409EFF"><MagicStick /></el-icon>
          <span>CodeAdventure</span>
        </div>
        <div class="nav-links">
          <el-space :size="20">
            <a href="#">首页</a>
            <a href="#">课程</a>
            <a href="#">社区</a>
            <a href="#">关于我们</a>
          </el-space>
        </div>
        <div class="mobile-menu">
          <el-icon :size="24"><Menu /></el-icon>
        </div>
      </div>
    </el-header>

    <!-- 主内容区 -->
    <el-main class="main-content">
      <!-- 欢迎标语 -->
      <section class="welcome-section">
        <h1>开始您的 <span class="highlight">Coding Adventure</span></h1>
        <p>学习编码的最有趣和对初学者友好的方式。无论您是完全的新手还是有一定经验，我们都能帮助您提升技能。</p>
      </section>

      <!-- 语言选择 -->
      <section class="language-section">
        <h2>选择您的编程语言</h2>
        <el-row :gutter="20" class="language-grid">
          <el-col
            v-for="language in languages"
            :key="language.name"
            :xs="24" :sm="12" :md="8" :lg="6" :xl="4"
          >
            <el-card
              class="language-card"
              :style="{ borderTop: `4px solid ${language.color}` }"
              @click="selectLanguage(language)"
              shadow="hover"
            >
              <div class="language-content">
                <span class="language-icon">{{ language.icon }}</span>
                <h3>{{ language.name }}</h3>
                <el-button
                  type="primary"
                  :style="{ backgroundColor: language.color }"
                  class="start-button"
                >
                  开始学习
                </el-button>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </section>

      <!-- 特点介绍 -->
      <section class="features-section">
        <h2>为什么选择我们的平台</h2>
        <el-row :gutter="20" class="features-grid">
          <el-col v-for="feature in features" :key="feature.title" :span="24" :md="8">
            <el-card class="feature-card" shadow="hover">
              <div class="feature-icon" :style="{ backgroundColor: feature.color + '20', color: feature.color }">
                <el-icon :size="36"><component :is="feature.icon" /></el-icon>
              </div>
              <h3>{{ feature.title }}</h3>
              <p>{{ feature.description }}</p>
            </el-card>
          </el-col>
        </el-row>
      </section>

      <!-- 行动号召 -->
      <section class="cta-section">
        <h2>准备好开始您的编程之旅了吗？</h2>
        <el-button type="primary" size="large" class="cta-button">
          立即开始学习
        </el-button>
      </section>
    </el-main>

    <!-- 页脚 -->
    <el-footer class="footer">
      <div class="footer-content">
        <div class="footer-section">
          <div class="footer-logo">
            <el-icon :size="24" color="#409EFF"><MagicStick /></el-icon>
            <span>CodeAdventure</span>
          </div>
          <p>让编程学习变得有趣而简单，开启您的编程冒险之旅。</p>
        </div>

        <div class="footer-section">
          <h3>快速链接</h3>
          <ul>
            <li><a href="#">首页</a></li>
            <li><a href="#">课程</a></li>
            <li><a href="#">社区</a></li>
            <li><a href="#">关于我们</a></li>
          </ul>
        </div>

        <div class="footer-section">
          <h3>编程语言</h3>
          <ul>
            <li v-for="language in languages" :key="language.name">
              <a href="#">{{ language.name }}</a>
            </li>
          </ul>
        </div>

        <div class="footer-section">
          <h3>联系我们</h3>
          <ul>
            <li>邮箱: contact@codeadventure.com</li>
            <li>微信: CodeAdventure</li>
            <li>微博: @CodeAdventure</li>
          </ul>
        </div>
      </div>

      <div class="copyright">
        &copy; {{ new Date().getFullYear() }} CodeAdventure. 保留所有权利。
      </div>
    </el-footer>
  </el-container>
</template>

<style scoped>
/* 基础样式 */
.home-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  font-family: 'Arial', sans-serif;
  color: #333;
  background-color: #f5f7fa;
}

/* 头部样式 */
.header {
  background-color: #fff;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  position: sticky;
  top: 0;
  z-index: 1000;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 100%;
  padding: 0 20px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 1.5rem;
  font-weight: bold;
  color: #409EFF;
}

.nav-links a {
  color: #666;
  text-decoration: none;
  transition: color 0.3s;
}

.nav-links a:hover {
  color: #409EFF;
}

.mobile-menu {
  display: none;
}

/* 主内容样式 */
.main-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px;
  flex: 1;
}

/* 欢迎区域 */
.welcome-section {
  text-align: center;
  margin-bottom: 60px;
}

.welcome-section h1 {
  font-size: 2.5rem;
  margin-bottom: 20px;
}

.welcome-section .highlight {
  color: #409EFF;
}

.welcome-section p {
  font-size: 1.1rem;
  color: #666;
  max-width: 800px;
  margin: 0 auto;
}

/* 语言选择区域 */
.language-section {
  margin-bottom: 60px;
}

.language-section h2 {
  text-align: center;
  margin-bottom: 40px;
  font-size: 2rem;
}

.language-grid {
  margin-top: 20px;
}

.language-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: transform 0.3s;
}

.language-card:hover {
  transform: translateY(-5px);
}

.language-content {
  text-align: center;
  padding: 20px 0;
}

.language-icon {
  font-size: 3rem;
  display: block;
  margin-bottom: 15px;
}

.language-card h3 {
  margin-bottom: 15px;
}

.start-button {
  width: 100%;
  margin-top: 10px;
  border: none;
}

/* 特点区域 */
.features-section {
  margin-bottom: 60px;
}

.features-section h2 {
  text-align: center;
  margin-bottom: 40px;
  font-size: 2rem;
}

.feature-card {
  height: 100%;
  padding: 20px;
  text-align: center;
}

.feature-icon {
  width: 70px;
  height: 70px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
}

.feature-card h3 {
  margin-bottom: 15px;
  font-size: 1.3rem;
}

.feature-card p {
  color: #666;
  line-height: 1.6;
}

/* 行动号召区域 */
.cta-section {
  text-align: center;
  padding: 60px 0;
}

.cta-section h2 {
  margin-bottom: 30px;
  font-size: 2rem;
}

.cta-button {
  padding: 15px 40px;
  font-size: 1.1rem;
}

/* 页脚样式 */
.footer {
  background-color: #2d3748;
  color: #fff;
  padding: 40px 20px 20px;
}

.footer-content {
  max-width: 1200px;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 40px;
  margin: 0 auto 40px;
}

.footer-section h3 {
  font-size: 1.2rem;
  margin-bottom: 20px;
  color: #fff;
}

.footer-section ul {
  list-style: none;
  padding: 0;
}

.footer-section li {
  margin-bottom: 10px;
}

.footer-section a {
  color: #a0aec0;
  text-decoration: none;
  transition: color 0.3s;
}

.footer-section a:hover {
  color: #fff;
}

.footer-logo {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 15px;
  font-size: 1.2rem;
  font-weight: bold;
}

.copyright {
  text-align: center;
  padding-top: 20px;
  border-top: 1px solid #4a5568;
  color: #a0aec0;
  font-size: 0.9rem;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .nav-links {
    display: none;
  }

  .mobile-menu {
    display: block;
  }

  .header-content {
    padding: 0 15px;
  }

  .welcome-section h1 {
    font-size: 2rem;
  }

  .language-section h2,
  .features-section h2,
  .cta-section h2 {
    font-size: 1.5rem;
  }
}
</style>
