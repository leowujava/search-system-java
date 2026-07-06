<template>
  <div class="task-management">
    <el-card>
      <div class="search-bar">
        <el-form :model="queryParams" inline>
          <el-form-item label="任务名称">
            <el-input v-model="queryParams.name" placeholder="请输入任务名称" clearable />
          </el-form-item>
          <el-form-item label="数据源">
            <el-input-number v-model="queryParams.sourceId" :min="1" placeholder="数据源ID" style="width: 150px" />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 100px">
              <el-option label="运行中" :value="1" />
              <el-option label="停止" :value="0" />
              <el-option label="暂停" :value="2" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      <div class="toolbar">
        <el-button type="primary" @click="handleAdd">新增任务</el-button>
      </div>
      <el-table :data="taskList" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="任务名称" width="150" />
        <el-table-column prop="taskType" label="任务类型" width="120">
          <template #default="{ row }">
            {{ row.taskType === 'FULL' ? '全量' : '增量' }}
          </template>
        </el-table-column>
        <el-table-column prop="schedule" label="调度表达式" width="150" />
        <el-table-column prop="sourceId" label="数据源" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : row.status === 2 ? 'warning' : 'info'">
              {{ row.status === 1 ? '运行中' : row.status === 2 ? '暂停' : '停止' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="executeStatus" label="执行状态" width="100">
          <template #default="{ row }">
            {{ row.executeStatus === 1 ? '成功' : row.executeStatus === 2 ? '失败' : '未执行' }}
          </template>
        </el-table-column>
        <el-table-column prop="lastRunTime" label="上次执行时间" width="180" />
        <el-table-column label="操作" fixed="right" width="220">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="success" @click="handleStart(row)">启动</el-button>
            <el-button link type="warning" @click="handleStop(row)">停止</el-button>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" @close="resetForm">
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-form-item label="任务名称" prop="name">
          <el-input v-model="formData.name" />
        </el-form-item>
        <el-form-item label="任务类型" prop="taskType">
          <el-select v-model="formData.taskType" style="width: 100%">
            <el-option label="全量同步" value="FULL" />
            <el-option label="增量同步" value="INCREMENTAL" />
          </el-select>
        </el-form-item>
        <el-form-item label="数据源ID" prop="sourceId">
          <el-input-number v-model="formData.sourceId" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="配置ID" prop="configId">
          <el-input-number v-model="formData.configId" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="调度表达式" prop="schedule">
          <el-input v-model="formData.schedule" placeholder="如: 0 0 2 * * ?" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :value="0">停止</el-radio>
            <el-radio :value="1">运行中</el-radio>
            <el-radio :value="2">暂停</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="formData.remark" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listTask, addTask, editTask, deleteTask, startTask, stopTask } from '@/api/task'

const loading = ref(false)
const taskList = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('新增任务')
const isEdit = ref(false)
const formRef = ref(null)

const queryParams = reactive({
  name: '',
  sourceId: null,
  status: null,
  pageNum: 1,
  pageSize: 10
})

const formData = reactive({
  id: null,
  name: '',
  taskType: 'FULL',
  sourceId: null,
  configId: null,
  schedule: '',
  status: 0,
  remark: ''
})

const formRules = {
  name: [{ required: true, message: '请输入任务名称', trigger: 'blur' }],
  taskType: [{ required: true, message: '请选择任务类型', trigger: 'change' }],
  sourceId: [{ required: true, message: '请输入数据源ID', trigger: 'blur' }],
  configId: [{ required: true, message: '请输入配置ID', trigger: 'blur' }],
  schedule: [{ required: true, message: '请输入调度表达式', trigger: 'blur' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await listTask(queryParams)
    taskList.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    taskList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const handleSearch = () => { queryParams.pageNum = 1; loadData() }
const handleReset = () => {
  queryParams.name = ''; queryParams.sourceId = null; queryParams.status = null; queryParams.pageNum = 1; loadData()
}

const handleAdd = () => {
  dialogTitle.value = '新增任务'; isEdit.value = false
  Object.assign(formData, {
    id: null, name: '', taskType: 'FULL', sourceId: null, configId: null,
    schedule: '', status: 0, remark: ''
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑任务'; isEdit.value = true
  Object.assign(formData, {
    id: row.id, name: row.name, taskType: row.taskType,
    sourceId: row.sourceId, configId: row.configId,
    schedule: row.schedule, status: row.status, remark: row.remark
  })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  try {
    if (isEdit.value) { await editTask(formData); ElMessage.success('修改成功') }
    else { await addTask(formData); ElMessage.success('新增成功') }
    dialogVisible.value = false; loadData()
  } catch (e) { ElMessage.error('操作失败') }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除任务"${row.name}"吗？`, '提示', { type: 'warning' })
    await deleteTask(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) { if (e === 'cancel') return }
}

const handleStart = async (row) => {
  try {
    await startTask(row.id)
    ElMessage.success('启动成功')
    loadData()
  } catch (e) { ElMessage.error('启动失败') }
}

const handleStop = async (row) => {
  try {
    await stopTask(row.id)
    ElMessage.success('停止成功')
    loadData()
  } catch (e) { ElMessage.error('停止失败') }
}

const resetForm = () => { formRef.value?.resetFields() }
onMounted(() => { loadData() })
</script>

<style scoped>
.task-management { padding: 20px; }
.search-bar { margin-bottom: 16px; }
.toolbar { margin-bottom: 16px; }
.pagination { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>