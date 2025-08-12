import { createRouter, createWebHistory } from 'vue-router'
import Login from '@/view/Login.vue'
import Home from '@/view/Home.vue'
import CodeEditor from '@/view/CodeEditor.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      redirect: '/login'  // 默认重定向到登录页
    },
    {
      path: '/home',
      name: 'Home',
      component: Home      // 明确定义 /home 路由
    },
    {
      path: '/login',
      name: 'Login',
      component: Login
    },
    {
      path: '/CodeEditor', // Python编程页面路由
      name: 'Python',
      component: CodeEditor,
      meta: {
        title: 'Python编程学习' // 页面标题
      }
    },

  ]
})

export default router
