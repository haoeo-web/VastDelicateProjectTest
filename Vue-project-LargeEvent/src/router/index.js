import {createRouter, createWebHistory} from 'vue-router'
import layout from '@/views/layout.vue'
import login from '@/views/Login.vue'
import articleCategory from '@/views/article/articleCategory.vue'
import articleManage from '@/views/article/articleManage.vue'
import userAvatar from '@/views/user/userAvatar.vue'
import userInfo from '@/views/user/userInfo.vue'


// 定义路由关系
const routes = [
  {
    path: '/',
    component: layout,
    redirect: '/article/manage',
    children: [
        {
            path: '/article/category',
            name: 'category',
            component: articleCategory
        },
        {
            path: '/article/manage',
            name: 'articleManage',
            component: articleManage
        },
        {
            path: '/user/avatar',
            name: 'userAvatar',
            component: userAvatar
        },
        {
            path: '/user/info',
            name: 'userInfo',
            component: userInfo
        },
        {
            path: '/user/resetPassword',
            name: 'userReSetPassword',
            component: () => import('@/views/user/userReSetPassword.vue')
        },
        {
            path: '/community',
            name: 'community',
            component: () => import('@/views/community.vue')
        }
    ]
  },
  {
    path: '/login',
    component: login,
  }
]

// 创建路由器
const router = createRouter({
  history: createWebHistory(),
  routes: routes,
})

// 导出路由器
export default router
