<template>
  <div class="login-log-management">
    <el-card>
      <div class="stats-bar">
        <el-row :gutter="20">
          <el-col :span="6">
            <el-statistic title="今日登录次数" :value="stats.todayCount" />
          </el-col>
          <el-col :span="6">
            <el-statistic title="成功次数" :value="stats.successCount" value-style="color: #67C23A" />
          </el-col>
          <el-col :span="6">
            <el-statistic title="失败次数" :value="stats.failCount" value-style="color: #F56C6C" />
          </el-col>
          <el-col :span="6">
            <el-statistic title="总记录数" :value="stats.total" />
          </el-col>
        </el-row>
      </div>
      <div class="search-bar">
        <el-form :model="queryParams" inline>
          <el-form-item label="用户账号">
            <el-input v-model="queryParams.loginName" placeholder="请输入用户账号" clearable />
          </el-form-item>
          <el-form-item label="登录状态">
            <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 120px">
              <el-option label="成功" :value="0" />
              <el-option label="失败" :value="1" />
            </el-select>
          </el-form-item>
          <el-form-item label="IP地址">
            <el-input v-model="queryParams.ipaddr" placeholder="请输入IP地址" clearable />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      <div class="toolbar">
        <el-button type="danger" @click="handleClean">清空</el-button>
        <el-button @click="loadStats">刷新统计</el-button>
      </div>
      <el-table :data="logList" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="loginName" label="用户账号" width="120" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === '0' ? 'success' : 'danger'">
              {{ row.status === '0' ? '成功' : '失败' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="ipaddr" label="IP地址" width="140" />
        <el-table-column prop="loginLocation" label="登录地点" width="150" />
        <el-table-column prop="browser" label="浏览器" width="120" />
        <el-table-column prop="os" label="操作系统" width="120" />
        <el-table-column prop="msg" label="提示消息" min-width="150" show-overflow-tooltip />
        <el-table-column prop="createTime" label="登录时间" width="180" />
        <el-table-column label="操作" fixed="right" width="100">
          <template #default="{ row }">
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination">
        <el-pagination
          v-model:current-page="queryParams.pageNum"
          v-model:page-size="queryParams.pageSize"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadData"
          @current-change="loadData"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listLoginLog, deleteLoginLog, cleanLoginLog, getLoginLogStats } from '@/api/monitor'

const loading = ref(false)
const logList = ref([])
const total = ref(0)
const stats = reactive({ todayCount: 0, successCount: 0, failCount: 0, total: 0 })

const queryParams = reactive({
  loginName: '',
  status: null,
  ipaddr: '',
  pageNum: 1,
  pageSize: 10
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await listLoginLog(queryParams)
    logList.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    logList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const loadStats = async () => {
  try {
    const res = await getLoginLogStats()
    Object.assign(stats, res.data)
  } catch (e) {
    // ignore
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  loadData()
}

const handleReset = () => {
  queryParams.loginName = ''
  queryParams.status = null
  queryParams.ipaddr = ''
  queryParams.pageNum = 1
  loadData()
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除该登录日志吗？', '提示', { type: 'warning' })
    await deleteLoginLog(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    if (e === 'cancel') return
    ElMessage.error('删除失败')
  }
}

const handleClean = async () => {
  try {
    await ElMessageBox.confirm('确定要清空所有登录日志吗？此操作不可恢复。', '警告', { type: 'warning' })
    await cleanLoginLog()
    ElMessage.success('清空成功')
    loadData()
    loadStats()
  } catch (e) {
    if (e === 'cancel') return
    ElMessage.error('清空失败')
  }
}

onMounted(() => {
  loadData()
  loadStats()
})
</script>

<style scoped>
.login-log-management {
  padding: 20px;
}
.stats-bar {
  margin-bottom: 20px;
}
.search-bar {
  margin-bottom: 16px;
}
.toolbar {
  margin-bottom: 16px;
}
.pagination {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}
</style>