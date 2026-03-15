<script setup>
</script>

<template>
  <div class="extra-page">
    <el-card>
      <template #header>
        <span>附加管理</span>
      </template>
      <p class="tip">此处可扩展公告、系统参数、关于我们等管理功能。</p>
      <el-empty description="暂无附加功能" />
    </el-card>
  </div>
</template>

<style scoped>
.extra-page {
  max-width: 640px;
}
.tip {
  color: #666;
  margin-bottom: 20px;
  font-size: 14px;
}
</style>
