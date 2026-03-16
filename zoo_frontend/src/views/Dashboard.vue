<script setup>
import { Collection, Document, Place, Calendar, BellFilled } from '@element-plus/icons-vue'
</script>

<template>
  <div class="dashboard">
    <div class="dashboard-header">
      <div>
        <h2>工作台</h2>
        <p class="tip">欢迎使用动物园管理后台，可从下方快捷入口进入常用模块。</p>
      </div>
    </div>
    <el-row :gutter="20" class="cards">
      <el-col :span="6">
        <el-card shadow="hover" class="card" @click="$router.push('/animal')">
          <div class="card-inner">
            <el-icon :size="40" color="#1a472a"><Collection /></el-icon>
            <span>动物管理</span>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="card" @click="$router.push('/knowledge')">
          <div class="card-inner">
            <el-icon :size="40" color="#1a472a"><Document /></el-icon>
            <span>知识库文档</span>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="card" @click="$router.push('/zone')">
          <div class="card-inner">
            <el-icon :size="40" color="#1a472a"><Place /></el-icon>
            <span>园区管理</span>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="card" @click="$router.push('/show-schedule')">
          <div class="card-inner">
            <el-icon :size="40" color="#1a472a"><Calendar /></el-icon>
            <span>演出日程管理</span>
          </div>
        </el-card>
      </el-col>
    </el-row>
    <el-row :gutter="20" class="cards second-row">
      <el-col :span="6">
        <el-card shadow="hover" class="card" @click="$router.push('/show-notice')">
          <div class="card-inner">
            <el-icon :size="40" color="#1a472a"><BellFilled /></el-icon>
            <span>通知管理</span>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.dashboard {
  max-width: none;
  margin: 0;
}
.dashboard-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.dashboard-header h2 {
  margin: 0 0 8px;
  color: #333;
}
.tip {
  margin: 0 0 24px;
  color: #666;
  font-size: 14px;
}
.cards {
  margin-top: 16px;
  margin-bottom: 4px;
}
.second-row {
  margin-top: 12px;
}
.card {
  cursor: pointer;
  border-radius: 8px;
}
.card-inner {
  display: flex;
  align-items: center;
  gap: 16px;
}
.card-inner span {
  font-size: 16px;
  font-weight: 500;
}
</style>
