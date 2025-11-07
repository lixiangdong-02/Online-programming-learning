import { createRouter, createWebHistory } from 'vue-router'
import Login from '@/view/Login.vue'
import Home from '@/view/Home.vue'
// import CodeEditor from '@/view/CodeEditor.vue'
import python from '@/view/languages/python.vue'
import java from '@/view/languages/Java.vue'
import mysql from '@/view/languages/Mysql.vue'
import c from '@/view/languages/C.vue'
import Go from '@/view/languages/Go.vue'
import cPlus from '@/view/languages/cPlus.vue'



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
      path: '/python', // Python编程页面路由
      name: 'python',
      component: python,
      meta: {
        title: 'Python编程学习' // 页面标题
      }
    },
    {
      path :'/java',
      name : 'Java',
      component : java,
      meta:{
        title: 'Java学习'
      }
    },
    {
      path :'/mysql',
      name:'Mysql',
      component:mysql,
      meta:{
        title: 'Mysql学习'
      }
    },
    {
      path:'/c',
      name:'C',
      component:c,
      meta:{
        title: 'C语言学习'
      }
    },
    {
      path:'/go',
      name:'Go',
      component:Go,
      meta:{
        title: 'Go语言学习'
      }
    },
    {
      path:'/cplus',
      name:'cPlus',
      component:cPlus,
      meta:{
        title: 'C++语言学习'
      }
    }


  ]
})

export default router
