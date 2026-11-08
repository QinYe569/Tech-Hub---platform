<template>
  <div class="home">
    <h1>计算机技术知识聚合与创作分享平台</h1>
    <p class="subtitle">前端骨架已就绪，开始你的第一个页面吧</p>

    <el-card class="status-card" shadow="never">
      <div class="status-row">
        <span>后端连通性：</span>
        <el-tag :type="backendOk ? 'success' : 'info'" effect="light">
          {{ backendOk ? '正常' : '未启动' }}
        </el-tag>
      </div>
      <div class="tip">
        启动后端后刷新本页面，连接正常即说明前后端联调打通。
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '../api/request'

const backendOk = ref(false)

onMounted(async () => {
  try {
    await request.get('/health')
    backendOk.value = true
  } catch (e) {
    backendOk.value = false
  }
})
</script>

<style scoped>
.home {
  padding: 40px;
  box-sizing: border-box;
}

h1 {
  font-size: 22px;
  color: #1a1b1c;
  margin: 0 0 8px 0;
}

.subtitle {
  font-size: 14px;
  color: #6b7280;
  margin: 0 0 24px 0;
}

.status-card {
  max-width: 420px;
  border-radius: 12px;
}

.status-row {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
}

.tip {
  margin-top: 10px;
  font-size: 12px;
  color: #6b7280;
  line-height: 1.6;
}
</style>
