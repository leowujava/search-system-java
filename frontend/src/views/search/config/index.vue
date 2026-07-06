<template>
  <div class="config-management">
    <el-card>
      <div class="search-bar">
        <el-form :model="queryParams" inline>
          <el-form-item label="配置名称">
            <el-input v-model="queryParams.name" placeholder="请输入配置名称" clearable />
          </el-form-item>
          <el-form-item label="数据源">
            <el-input-number v-model="queryParams.sourceId" :min="1" placeholder="数据源ID" style="width: 150px" />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="queryParams.status" placeholder="请选择" clearable style="width: 120px">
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
        <el-button type="primary" @click="handleAdd">新增配置</el-button>
      </div>
      <el-table :data="configList" v-loading="loading" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="配置名称" width="150" />
        <el-table-column prop="queryType" label="查询类型" width="120" />
        <el-table-column prop="sourceId" label="数据源ID" width="100" />
        <el-table-column prop="pageSize" label="分页大小" width="100" />
        <el-table-column prop="enableHighlight" label="高亮" width="80">
          <template #default="{ row }">
            <el-tag :type="row.enableHighlight === 1 ? 'success' : 'info'">
              {{ row.enableHighlight === 1 ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" fixed="right" width="160">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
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
        <el-form-item label="配置名称" prop="name">
          <el-input v-model="formData.name" />
        </el-form-item>
        <el-form-item label="数据源ID" prop="sourceId">
          <el-input-number v-model="formData.sourceId" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="查询类型" prop="queryType">
          <el-select v-model="formData.queryType" style="width: 100%">
            <el-option label="关键词搜索" value="KEYWORD" />
            <el-option label="语义搜索" value="SEMANTIC" />
            <el-option label="混合搜索" value="HYBRID" />
            <el-option label="全文搜索" value="FULLTEXT" />
          </el-select>
        </el-form-item>
        <el-form-item label="查询字段" prop="queryFields">
          <el-input v-model="queryFieldsText" type="textarea" :rows="2" placeholder="每行一个字段" />
        </el-form-item>
        <el-form-item label="返回字段" prop="returnFields">
          <el-input v-model="returnFieldsText" type="textarea" :rows="2" placeholder="每行一个字段" />
        </el-form-item>
        <el-form-item label="过滤参数" prop="filterParams">
          <el-input v-model="formData.filterParams" type="textarea" :rows="3" placeholder="JSON格式" />
        </el-form-item>
        <el-form-item label="排序配置" prop="sortConfig">
          <el-input v-model="formData.sortConfig" type="textarea" :rows="2" placeholder="JSON格式" />
        </el-form-item>
        <el-form-item label="分页大小" prop="pageSize">
          <el-input-number v-model="formData.pageSize" :min="1" :max="1000" style="width: 100%" />
        </el-form-item>
        <el-form-item label="启用高亮" prop="enableHighlight">
          <el-radio-group v-model="formData.enableHighlight">
            <el-radio :value="1">是</el-radio>
            <el-radio :value="0">否</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="高亮字段" prop="highlightFields">
          <el-input v-model="highlightFieldsText" type="textarea" :rows="2" placeholder="每行一个字段" />
        </el-form-item>
        <el-form-item label="重排序配置" prop="rerankConfig">
          <el-input v-model="formData.rerankConfig" type="textarea" :rows="2" placeholder="JSON格式" />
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
import { ref, reactive, onMounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listConfig, addConfig, editConfig, deleteConfig } from '@/api/config'

const loading = ref(false)
const configList = ref([])
const total = ref(0)
const dialogVisible = ref(false)
const dialogTitle = ref('新增配置')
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
  sourceId: null,
  name: '',
  queryType: 'KEYWORD',
  queryFields: '',
  returnFields: '',
  filterParams: '',
  sortConfig: '',
  pageSize: 10,
  enableHighlight: 0,
  highlightFields: '',
  rerankConfig: '',
  status: 1,
  remark: ''
})

const formRules = {
  name: [{ required: true, message: '请输入配置名称', trigger: 'blur' }],
  sourceId: [{ required: true, message: '请输入数据源ID', trigger: 'blur' }]
}

const queryFieldsText = computed({
  get: () => formData.queryFields || '',
  set: val => formData.queryFields = val
})
const returnFieldsText = computed({
  get: () => formData.returnFields || '',
  set: val => formData.returnFields = val
})
const highlightFieldsText = computed({
  get: () => formData.highlightFields || '',
  set: val => formData.highlightFields = val
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await listConfig(queryParams)
    configList.value = res.data?.records || []
    total.value = res.data?.total || 0
  } catch (e) {
    configList.value = []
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
  dialogTitle.value = '新增配置'; isEdit.value = false
  Object.assign(formData, {
    id: null, sourceId: null, name: '', queryType: 'KEYWORD', queryFields: '', returnFields: '',
    filterParams: '', sortConfig: '', pageSize: 10, enableHighlight: 0, highlightFields: '',
    rerankConfig: '', status: 1, remark: ''
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑配置'; isEdit.value = true
  Object.assign(formData, {
    id: row.id, sourceId: row.sourceId, name: row.name, queryType: row.queryType,
    queryFields: row.queryFields || '', returnFields: row.returnFields || '',
    filterParams: row.filterParams || '', sortConfig: row.sortConfig || '',
    pageSize: row.page_size || 10, enableHighlight: row.enableHighlight || 0,
    highlightFields: row.highlightFields || '', rerankConfig: row.rerankConfig || '',
    status: row.status, remark: row.remark
  })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  await formRef.value.validate()
  try {
    if (isEdit.value) { await editConfig(formData); ElMessage.success('修改成功') }
    else { await addConfig(formData); ElMessage.success('新增成功') }
    dialogVisible.value = false; loadData()
  } catch (e) { ElMessage.error('操作失败') }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除配置"${row.name}"吗？`, '提示', { type: 'warning' })
    await deleteConfig(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) { if (e === 'cancel') return }
}

const resetForm = () => { formRef.value?.resetFields() }
onMounted(() => { loadData() })
</script>

<style scoped>
.config-management { padding: 20px; }
.search-bar { margin-bottom: 16px; }
.toolbar { margin-bottom: 16px; }
.pagination { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>