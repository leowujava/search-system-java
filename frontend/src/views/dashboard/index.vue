<template>
  <div class="dashboard-container">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-icon" style="background: #409EFF;">
              <el-icon><user /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.users }}</div>
              <div class="stat-label">用户数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-icon" style="background: #67C23A;">
              <el-icon><circle-check /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.roles }}</div>
              <div class="stat-label">角色数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-icon" style="background: #E6A23C;">
              <el-icon><document /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.logs }}</div>
              <div class="stat-label">操作日志</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="stat-card">
            <div class="stat-icon" style="background: #F56C6C">
              <el-icon><search /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.tasks }}</div>
              <div class="stat-label">搜索任务</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-card style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>系统信息</span>
        </div>
      </template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="服务器名称">Search Server</el-descriptions-item>
        <el-descriptions-item label="操作系统">Linux</el-descriptions-item>
        <el-descriptions-item label="JVM版本">OpenJDK 17</el-descriptions-item>
        <el-descriptions-item label="运行时长">--</el-descriptions-item>
        <el-descriptions-item label="CPU使用率">--</el-descriptions-item>
        <el-descriptions-item label="内存使用率">--</el-descriptions-item>
      </el-descriptions>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'

const stats = ref({
  users: 0,
  roles: 0,
  logs: 0,
  tasks: 0
})

const loadStats = async () => {
  try {
    const userRes = await request.get('/user/list?pageNum=1&pageSize=1')
    stats.value.users = userRes.data?.total || 0
    stats.value.roles = 22
    stats.value.logs = 0
    stats.value.tasks = 0
  } catch (e) {
    stats.value.users = 0
  }
}

onMounted(() => {
  loadStats()
})
</script>

<style scoped>
.dashboard-container {
  padding: 20px;
}
.stat-card {
  display: flex;
  align-items: center;
  padding: 10px 0;
}
.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 24px;
  margin-right: 16px;
}
.stat-info .stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}
.stat-info .stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}
</style>