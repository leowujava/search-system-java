<template>
  <div class="source-management">
    <el-card>
      <div class="search-bar">
        <el-form :model="queryParams" inline>
          <el-form-item label="数据源名称">
            <el-input v-model="queryParams.name" placeholder="请输入数据源名称" clearable />
          </el-form-item>
          <el-form-item label="类型">
            <el-select v-model="queryParams.sourceType" placeholder="请选择" clearable popper-class="source-select-dropdown" style="width: 120px">
              <el-option label="MySQL" value="MYSQL" />
              <el-option label="Elasticsearch" value="ELASTICSEARCH" />
              <el-option label="HTTP API" value="HTTP_API" />
              <el-option label="数据库" value="DATABASE" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="queryParams.status" placeholder="请选择" clearable popper-class="source-select-dropdown" style="width: 120px">
              <el-option label="启用" :value="1" />
              <el-option label="禁用" :value="0" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      <div class="toolbar">
        <el-button type="primary" @click="handleAdd">新增数据源</el-button>
      </div>
      <el-table
        :data="sourceList"
        v-loading="loading"
        border
        stripe
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="数据源名称" />
        <el-table-column prop="sourceType" label="类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getSourceTypeTagType(row.sourceType)">
              {{ getSourceTypeLabel(row.sourceType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="host" label="连接地址" width="150">
          <template #default="{ row }">
            {{ row.host }}{{ row.port ? ':' + row.port : '' }}
          </template>
        </el-table-column>
        <el-table-column prop="databaseName" label="数据库名" width="150" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" fixed="right" width="220">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="success" @click="handleTest(row)">测试</el-button>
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
        <el-form-item label="数据源名称" prop="name">
          <el-input v-model="formData.name" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="类型" prop="sourceType">
          <el-select v-model="formData.sourceType" popper-class="source-select-dropdown" style="width: 100%">
            <el-option label="MySQL" value="MYSQL" />
            <el-option label="Elasticsearch" value="ELASTICSEARCH" />
            <el-option label="HTTP API" value="HTTP_API" />
            <el-option label="数据库" value="DATABASE" />
          </el-select>
        </el-form-item>
        <el-form-item label="连接地址" prop="host">
          <el-input v-model="formData.host" placeholder="如: 127.0.0.1" />
        </el-form-item>
        <el-form-item label="端口" prop="port">
          <el-input-number v-model="formData.port" :min="0" :max="65535" style="width: 100%" />
        </el-form-item>
        <el-form-item label="数据库名" prop="databaseName">
          <el-input v-model="formData.databaseName" />
        </el-form-item>
        <el-form-item label="用户名" prop="username">
          <el-input v-model="formData.username" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="formData.password" type="password" show-password placeholder="新增时必填，编辑时留空则不修改" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="formData.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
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
import { listSource, addSource, editSource, deleteSource, testConnection } from '@/api/source'

const loading = ref(false)
const sourceList = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('新增数据源')
const isEdit = ref(false)
const formRef = ref(null)

const queryParams = reactive({
  name: '',
  sourceType: '',
  status: null,
  pageNum: 1,
  pageSize: 10
})

const formData = reactive({
  id: null,
  name: '',
  sourceType: 'MYSQL',
  host: '',
  port: 3306,
  databaseName: '',
  username: '',
  password: '',
  remark: '',
  status: 1
})

const formRules = {
  name: [{ required: true, message: '请输入数据源名称', trigger: 'blur' }],
  sourceType: [{ required: true, message: '请选择数据源类型', trigger: 'change' }],
  host: [{ required: true, message: '请输入连接地址', trigger: 'blur' }],
  port: [{ required: true, message: '请输入端口号', trigger: 'blur' }],
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }]
}

const getSourceTypeLabel = (type) => {
  const map = { MYSQL: 'MySQL', ELASTICSEARCH: 'Elasticsearch', HTTP_API: 'HTTP API', DATABASE: '数据库' }
  return map[type] || type || '--'
}

const getSourceTypeTagType = (type) => {
  const map = { MYSQL: '', ELASTICSEARCH: 'warning', HTTP_API: 'info', DATABASE: 'success' }
  return map[type] || ''
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await listSource(queryParams)
    sourceList.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    sourceList.value = []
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
  queryParams.name = ''
  queryParams.sourceType = ''
  queryParams.status = null
  queryParams.pageNum = 1
  loadData()
}

const handleAdd = () => {
  dialogTitle.value = '新增数据源'
  isEdit.value = false
  Object.assign(formData, {
    id: null,
    name: '',
    sourceType: 'MYSQL',
    host: '',
    port: 3306,
    databaseName: '',
    username: '',
    password: '',
    remark: '',
    status: 1
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑数据源'
  isEdit.value = true
  Object.assign(formData, {
    id: row.id,
    name: row.name,
    sourceType: row.sourceType,
    host: row.host,
    port: row.port || 3306,
    databaseName: row.databaseName,
    username: row.username,
    password: '',
    remark: row.remark,
    status: row.status
  })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  try {
    if (isEdit.value) {
      await editSource(formData)
      ElMessage.success('修改成功')
    } else {
      await addSource(formData)
      ElMessage.success('新增成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除数据源"${row.name}"吗？`, '提示', { type: 'warning' })
    await deleteSource(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    if (e === 'cancel') return
    ElMessage.error('删除失败')
  }
}

const handleTest = async (row) => {
  try {
    const res = await testConnection(row.id)
    const testResult = res.data?.testResult
    const testStatus = res.data?.testStatus
    
    if (testStatus === 1) {
      ElMessage.success(`测试连接成功: ${testResult}`)
    } else {
      ElMessage.error(`测试连接失败: ${testResult}`)
    }
    loadData()
  } catch (e) {
    ElMessage.error('测试连接失败')
  }
}

const resetForm = () => {
  formRef.value?.resetFields()
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.source-management {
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
.source-select-dropdown {
  min-width: 150px !important;
}
</style>