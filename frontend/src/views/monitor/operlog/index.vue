<template>
  <div class="oper-log-management">
    <el-card>
      <div class="search-bar">
        <el-form :model="queryParams" inline>
          <el-form-item label="模块标题">
            <el-input v-model="queryParams.title" placeholder="请输入模块标题" clearable />
          </el-form-item>
          <el-form-item label="操作人员">
            <el-input v-model="queryParams.operName" placeholder="请输入操作人员" clearable />
          </el-form-item>
          <el-form-item label="操作类型">
            <el-select v-model="queryParams.businessType" placeholder="请选择" clearable style="width: 120px">
              <el-option label="其他" value="0" />
              <el-option label="新增" value="1" />
              <el-option label="修改" value="2" />
              <el-option label="删除" value="3" />
              <el-option label="导入" value="6" />
              <el-option label="导出" value="5" />
              <el-option label="清空" value="8" />
              <el-option label="授权" value="4" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 120px">
              <el-option label="正常" value="0" />
              <el-option label="异常" value="1" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      <div class="toolbar">
        <el-button type="danger" @click="handleClean">清空</el-button>
      </div>
      <el-table :data="logList" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="模块标题" min-width="120" />
        <el-table-column prop="businessType" label="操作类型" width="100">
          <template #default="{ row }">
            {{ getBusinessTypeLabel(row.businessType) }}
          </template>
        </el-table-column>
        <el-table-column prop="requestMethod" label="请求方法" width="120" />
        <el-table-column prop="operName" label="操作人员" width="100" />
        <el-table-column prop="operUrl" label="请求URL" min-width="200" show-overflow-tooltip />
        <el-table-column prop="operIp" label="操作IP" width="140" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === '0' ? 'success' : 'danger'">
              {{ row.status === '0' ? '成功' : '异常' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="costTime" label="耗时" width="100">
          <template #default="{ row }">
            {{ row.costTime ? row.costTime + 'ms' : '--' }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="操作时间" width="180" />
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

    <el-dialog v-model="detailVisible" title="操作日志详情" width="700px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="ID">{{ detail.id }}</el-descriptions-item>
        <el-descriptions-item label="模块标题">{{ detail.title }}</el-descriptions-item>
        <el-descriptions-item label="操作类型">{{ getBusinessTypeLabel(detail.businessType) }}</el-descriptions-item>
        <el-descriptions-item label="请求方法">{{ detail.requestMethod }}</el-descriptions-item>
        <el-descriptions-item label="操作人员">{{ detail.operName }}</el-descriptions-item>
        <el-descriptions-item label="操作时间">{{ detail.createTime }}</el-descriptions-item>
        <el-descriptions-item label="请求URL" :span="2">{{ detail.operUrl }}</el-descriptions-item>
        <el-descriptions-item label="操作IP">{{ detail.operIp }}</el-descriptions-item>
        <el-descriptions-item label="耗时">{{ detail.costTime ? detail.costTime + 'ms' : '--' }}</el-descriptions-item>
        <el-descriptions-item label="请求参数" :span="2">
          <el-input v-model="detail.operParam" type="textarea" :rows="5" readonly />
        </el-descriptions-item>
        <el-descriptions-item label="返回参数" :span="2">
          <el-input v-model="detail.jsonResult" type="textarea" :rows="5" readonly />
        </el-descriptions-item>
        <el-descriptions-item label="错误消息" :span="2">
          <el-input v-model="detail.errorMsg" type="textarea" :rows="3" readonly />
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listOperLog, cleanOperLog, deleteOperLog } from '@/api/monitor'

const loading = ref(false)
const logList = ref([])
const total = ref(0)
const detailVisible = ref(false)
const detail = ref({})

const queryParams = reactive({
  title: '',
  operName: '',
  businessType: '',
  status: '',
  pageNum: 1,
  pageSize: 10
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await listOperLog(queryParams)
    logList.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    logList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.pageNum = 1
  loadData()
}

const handleReset = () => {
  queryParams.title = ''
  queryParams.operName = ''
  queryParams.businessType = ''
  queryParams.status = ''
  queryParams.pageNum = 1
  loadData()
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除该操作日志吗？`, '提示', { type: 'warning' })
    await deleteOperLog(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    if (e === 'cancel') return
    ElMessage.error('删除失败')
  }
}

const handleClean = async () => {
  try {
    await ElMessageBox.confirm('确定要清空所有操作日志吗？此操作不可恢复。', '警告', { type: 'warning' })
    await cleanOperLog()
    ElMessage.success('清空成功')
    loadData()
  } catch (e) {
    if (e === 'cancel') return
    ElMessage.error('清空失败')
  }
}

const getBusinessTypeLabel = (type) => {
  const map = { '0': '其他', '1': '新增', '2': '修改', '3': '删除', '4': '授权', '5': '导出', '6': '导入', '7': '强退', '8': '生成代码' }
  return map[type] || type || '--'
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.oper-log-management {
  padding: 20px;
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