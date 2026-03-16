<script setup>
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { userStore } from '../stores/user'
import { logout } from '../api/auth'
import {
  House,
  Collection,
  Document,
  Place,
  User,
  Setting,
  Calendar,
  BellFilled,
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

const menus = computed(() => {
  const list = [
    { path: '/dashboard', title: '工作台', icon: House },
    { path: '/animal', title: '动物管理', icon: Collection },
    { path: '/knowledge', title: '知识库文档', icon: Document },
    { path: '/zone', title: '园区管理', icon: Place },
    { path: '/show-schedule', title: '演出日程管理', icon: Calendar },
    { path: '/show-notice', title: '通知管理', icon: BellFilled },
    { path: '/extra', title: '附加管理', icon: Setting },
  ]
  if (userStore.isAdmin) {
    list.splice(4, 0, { path: '/staff', title: '系统员工管理', icon: User })
  }
  return list
})

const activeMenu = computed(() => route.path)

async function handleLogout() {
  await ElMessageBox.confirm('确定退出登录？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  }).catch(() => {})
  try {
    await logout()
  } catch (_) {}
  userStore.logout()
  router.push('/login')
}
</script>

<template>
  <el-container class="layout">
    <el-aside width="220px" class="aside">
      <div class="logo">动物园管理</div>
      <el-menu :default-active="activeMenu" router class="aside-menu">
        <el-menu-item v-for="m in menus" :key="m.path" :index="m.path">
          <el-icon><component :is="m.icon" /></el-icon>
          <span>{{ m.title }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container direction="vertical">
      <el-header class="header">
        <span class="header-title">{{ route.meta?.title || '管理后台' }}</span>
        <div class="header-right">
          <el-avatar
            :size="36"
            :src="userStore.user?.avatar_url"
            class="header-avatar"
          >
            {{ (userStore.user?.realName || userStore.user?.username || '?').charAt(0) }}
          </el-avatar>
          <span class="user-name">{{ userStore.user?.realName || userStore.user?.username }}</span>
          <el-button type="danger" link @click="handleLogout">退出</el-button>
        </div>
      </el-header>
      <el-main class="main">
        <router-view v-slot="{ Component }">
          <keep-alive :include="[]">
            <component :is="Component" />
          </keep-alive>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.layout {
  height: 100vh;
}
.aside {
  background: #1a472a;
  color: #fff;
}
.logo {
  height: 56px;
  line-height: 56px;
  text-align: center;
  font-weight: bold;
  font-size: 16px;
  color: #fff;
  border-bottom: 1px solid rgba(255,255,255,0.1);
}
.aside-menu {
  border: none;
  background: transparent;
}
.aside-menu .el-menu-item {
  color: rgba(255,255,255,0.85);
}
.aside-menu .el-menu-item:hover,
.aside-menu .el-menu-item.is-active {
  background: rgba(255,255,255,0.15);
  color: #fff;
}
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border-bottom: 1px solid #eee;
  padding: 0 20px;
}
.header-title {
  font-size: 16px;
  font-weight: 500;
}
.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}
.header-avatar {
  flex-shrink: 0;
}
.user-name {
  color: #666;
  font-size: 14px;
}
.main {
  background: #f5f7fa;
  padding: 16px;
  overflow: auto;
}
</style>
