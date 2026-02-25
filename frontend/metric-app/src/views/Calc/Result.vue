<template>
  <div class="calc-result">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>计算结果</span>
        </div>
      </template>

      <el-alert type="info" :closable="false" show-icon style="margin-bottom: 20px">
        <template #title>
          <strong>开发中</strong> - 该模块正在开发中，敬请期待
        </template>
      </el-alert>

      <el-empty description="计算结果功能开发中..." />
    </el-card>
  </div>
</template>

<script setup>
</script>

<style scoped>
.calc-result {
  height: 100%;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
