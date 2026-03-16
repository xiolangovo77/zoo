import { createRouter, createWebHashHistory } from 'vue-router'
import { userStore } from '../stores/user'
import Layout from '../views/Layout.vue'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('../views/Login.vue'),
    meta: { public: true },
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('../views/Dashboard.vue'), meta: { title: '工作台' } },
      { path: 'animal', name: 'Animal', component: () => import('../views/animal/AnimalManage.vue'), meta: { title: '动物管理' } },
      { path: 'knowledge', name: 'Knowledge', component: () => import('../views/knowledge/KnowledgeManage.vue'), meta: { title: '知识库文档' } },
      { path: 'zone', name: 'Zone', component: () => import('../views/zone/ZoneManage.vue'), meta: { title: '园区管理' } },
      { path: 'show-schedule', name: 'ShowSchedule', component: () => import('../views/show/ShowScheduleManage.vue'), meta: { title: '演出日程管理' } },
      { path: 'show-notice', name: 'ShowNotice', component: () => import('../views/show/ShowNoticeManage.vue'), meta: { title: '通知管理' } },
      { path: 'staff', name: 'Staff', component: () => import('../views/staff/StaffManage.vue'), meta: { title: '系统员工管理', adminOnly: true } },
      { path: 'extra', name: 'Extra', component: () => import('../views/Extra.vue'), meta: { title: '附加管理' } },
    ],
  },
]

const router = createRouter({
  history: createWebHashHistory(),
  routes,
})

router.beforeEach((to) => {
  if (to.meta.public) {
    return true
  }
  if (!userStore.isLoggedIn) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.meta.adminOnly && !userStore.isAdmin) {
    return { path: '/dashboard' }
  }
  return true
})

export default router
