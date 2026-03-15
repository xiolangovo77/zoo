<script setup>
import { onMounted } from 'vue'
import { Collection, Document, Place } from '@element-plus/icons-vue'
</script>

<template>
  <div class="dashboard">
    <h2>工作台</h2>
    <p class="tip">欢迎使用动物园管理后台，请从左侧菜单进入各模块。</p>
    <el-row :gutter="16" class="cards">
      <el-col :span="8">
        <el-card shadow="hover" class="card" @click="$router.push('/animal')">
          <div class="card-inner">
            <el-icon :size="40" color="#1a472a"><Collection /></el-icon>
            <span>动物管理</span>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="card" @click="$router.push('/knowledge')">
          <div class="card-inner">
            <el-icon :size="40" color="#1a472a"><Document /></el-icon>
            <span>知识库文档</span>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover" class="card" @click="$router.push('/zone')">
          <div class="card-inner">
            <el-icon :size="40" color="#1a472a"><Place /></el-icon>
            <span>园区管理</span>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.dashboard {
  max-width: 900px;
}
.dashboard h2 {
  margin: 0 0 8px;
  color: #333;
}
.tip {
  margin: 0 0 24px;
  color: #666;
  font-size: 14px;
}
.cards {
  margin-top: 20px;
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
