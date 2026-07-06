<template>
  <div class="menu-management">
    <el-card>
      <div class="search-bar">
        <el-form :model="queryParams" inline>
          <el-form-item label="菜单名称">
            <el-input v-model="queryParams.name" placeholder="请输入菜单名称" clearable />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="queryParams.visible" placeholder="请选择" clearable>
              <el-option label="显示" :value="1" />
              <el-option label="隐藏" :value="0" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>
      <div class="toolbar">
        <el-button type="primary" @click="handleAdd">新增菜单</el-button>
        <el-button @click="handleExpand">展开/折叠</el-button>
        <el-button @click="handleRefresh">刷新</el-button>
      </div>
      <el-table
        :data="filteredMenuList"
        v-loading="loading"
        border
        stripe
        row-key="id"
        :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
        :default-expand-all="isExpanded"
      >
        <el-table-column prop="name" label="菜单名称" min-width="180">
          <template #default="{ row }">
            <span v-if="row.icon" class="menu-name-with-icon">
              <el-icon><component :is="row.icon" /></el-icon>
              <span>{{ row.name }}</span>
            </span>
            <span v-else>{{ row.name }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="type" label="类型" width="80">
          <template #default="{ row }">
            <el-tag :type="row.type === 0 ? 'primary' : row.type === 1 ? 'success' : 'warning'">
              {{ getTypeLabel(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="icon" label="图标" width="80">
          <template #default="{ row }">
            <el-icon v-if="row.icon"><component :is="row.icon" /></el-icon>
          </template>
        </el-table-column>
        <el-table-column prop="path" label="路由路径" min-width="150" />
        <el-table-column prop="component" label="组件路径" min-width="180" />
        <el-table-column prop="permission" label="权限标识" min-width="150" />
        <el-table-column prop="sort" label="排序" width="80" />
        <el-table-column prop="visible" label="显示" width="80">
          <template #default="{ row }">
            <el-tag :type="row.visible === 1 ? 'success' : 'info'">
              {{ row.visible === 1 ? '显示' : '隐藏' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right" width="180">
          <template #default="{ row }">
            <el-button link type="primary" @click="handleAddChild(row)" v-if="row.type !== 2">添加下级</el-button>
            <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="650px" @close="resetForm" destroy-on-close>
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="100px">
        <el-form-item label="菜单类型">
          <el-radio-group v-model="formData.type" @change="handleTypeChange">
            <el-radio :value="0">目录</el-radio>
            <el-radio :value="1">菜单</el-radio>
            <el-radio :value="2">按钮</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="菜单名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入菜单名称" />
        </el-form-item>
        <el-form-item label="父级菜单" prop="parentId">
          <el-tree-select
            v-model="formData.parentId"
            :data="menuTreeForSelect"
            :props="{ label: 'name', children: 'children' }"
            check-strictly
            placeholder="顶级菜单"
            :render-after-expand="false"
          />
        </el-form-item>
        <el-form-item label="路由路径" prop="path" v-if="formData.type === 1">
          <el-input v-model="formData.path" placeholder="请输入路由路径，如：system/user" />
        </el-form-item>
        <el-form-item label="组件路径" prop="component" v-if="formData.type === 1">
          <el-input v-model="formData.component" placeholder="请输入组件路径，如：system/user/index" />
        </el-form-item>
        <el-form-item label="重定向" v-if="formData.type === 0">
          <el-input v-model="formData.redirect" placeholder="请输入重定向路径" />
        </el-form-item>
        <el-form-item label="权限标识" v-if="formData.type === 2">
          <el-input v-model="formData.permission" placeholder="请输入权限标识，如：system:user:list" />
        </el-form-item>
        <el-form-item label="图标" prop="icon" style="width: 100%;">
          <IconSelector v-model="formData.icon" @change="onIconChange" />
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="formData.sort" :min="0" :max="999" />
        </el-form-item>
        <el-form-item label="显示状态" prop="visible" v-if="formData.type !== 2">
          <el-radio-group v-model="formData.visible">
            <el-radio :value="1">显示</el-radio>
            <el-radio :value="0">隐藏</el-radio>
          </el-radio-group>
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
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMenuTree, addMenu, editMenu, deleteMenu } from '@/api/menu'
import IconSelector from '@/components/IconSelector.vue'

const loading = ref(false)
const menuList = ref([])
const isExpanded = ref(true)
const dialogVisible = ref(false)
const dialogTitle = ref('新增菜单')
const formRef = ref(null)
const parentIdStack = ref(null)

const queryParams = reactive({
  name: '',
  visible: null
})

const formData = reactive({
  id: null,
  parentId: null,
  name: '',
  path: '',
  component: '',
  redirect: '',
  permission: '',
  icon: '',
  sort: 0,
  type: 1,
  visible: 1
})

const formRules = {
  name: [{ required: true, message: '请输入菜单名称', trigger: 'blur' }],
  path: [{ required: true, message: '请输入路由路径', trigger: 'blur' }],
  component: [{ required: true, message: '请输入组件路径', trigger: 'blur' }]
}

const getTypeLabel = (type) => {
  const map = { 0: '目录', 1: '菜单', 2: '按钮' }
  return map[type] ?? '--'
}

const filteredTree = (menus, name, visible) => {
  const result = []
  for (const menu of (menus || [])) {
    const nameMatch = !name || menu.name?.includes(name)
    const visibleMatch = visible === null || menu.visible === visible
    const children = filteredTree(menu.children || [], name, visible)
    if ((nameMatch && visibleMatch) || children.length > 0) {
      result.push({ ...menu, children })
    }
  }
  return result
}

const filteredMenuList = computed(() => {
  return filteredTree(menuList.value, queryParams.name, queryParams.visible)
})

const findMenuById = (menus, id) => {
  for (const menu of (menus || [])) {
    if (menu.id === id) return menu
    if (menu.children) {
      const found = findMenuById(menu.children, id)
      if (found) return found
    }
  }
  return null
}

const getDescendantIds = (menu) => {
  const ids = new Set()
  if (!menu.children || menu.children.length === 0) return ids
  for (const child of menu.children) {
    ids.add(child.id)
    getDescendantIds(child).forEach(id => ids.add(id))
  }
  return ids
}

const menuTreeForSelect = computed(() => {
  const excludeSet = new Set()
  if (formData.id != null) {
    const current = findMenuById(menuList.value, formData.id)
    if (current) {
      getDescendantIds(current).forEach(id => excludeSet.add(id))
    }
    excludeSet.add(formData.id)
  }
  const filterChildren = (menus) => {
    return menus
      .filter(m => !excludeSet.has(m.id))
      .map(m => ({ ...m, children: filterChildren(m.children || []) }))
  }
  return filterChildren(menuList.value || [])
})

const loadData = async () => {
  loading.value = true
  try {
    const res = await getMenuTree()
    menuList.value = res.data ?? []
  } catch (e) {
    menuList.value = []
  } finally {
    loading.value = false
  }
}

const handleTypeChange = () => {
  if (formData.type === 2) {
    formData.path = ''
    formData.component = ''
    formData.redirect = ''
  }
  if (formData.type === 0) {
    formData.component = ''
    formData.permission = ''
  }
}

const onIconChange = (icon) => {
  // icon parameter currently unused, kept for compatibility
}

const handleSearch = () => {
  loadData()
}

const handleReset = () => {
  queryParams.name = ''
  queryParams.visible = null
  loadData()
}

const handleExpand = () => {
  isExpanded.value = !isExpanded.value
}

const handleRefresh = () => {
  loadData()
}

const handleAdd = () => {
  dialogTitle.value = '新增菜单'
  parentIdStack.value = null
  resetFormData()
  dialogVisible.value = true
}

const handleAddChild = (row) => {
  dialogTitle.value = '新增菜单'
  parentIdStack.value = row.id
  resetFormData()
  formData.parentId = row.id
  dialogVisible.value = true
}

const handleEdit = (row) => {
  dialogTitle.value = '编辑菜单'
  parentIdStack.value = null
  Object.assign(formData, {
    id: row.id,
    parentId: row.parentId,
    name: row.name,
    path: row.path ?? '',
    component: row.component ?? '',
    redirect: row.redirect ?? '',
    permission: row.permission ?? '',
    icon: row.icon ?? '',
    sort: row.sort ?? 0,
    type: row.type ?? 1,
    visible: row.visible ?? 1
  })
  dialogVisible.value = true
}

const resetFormData = () => {
  Object.assign(formData, {
    id: null,
    parentId: null,
    name: '',
    path: '',
    component: '',
    redirect: '',
    permission: '',
    icon: '',
    sort: 0,
    type: 1,
    visible: 1
  })
}

const handleSubmit = async () => {
  await formRef.value.validate()
  try {
    const data = { ...formData }
    if (data.parentId === 0 || data.parentId === null || data.parentId === undefined) {
      data.parentId = null
    }
    if (data.type === 2) {
      data.path = ''
      data.component = ''
      data.redirect = ''
    }
    if (data.id === null) {
      await addMenu(data)
      ElMessage.success('新增成功')
    } else {
      await editMenu(data)
      ElMessage.success('修改成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除菜单"${row.name}"吗？删除后将同时删除其所有子菜单。`, '提示', { type: 'warning' })
    await deleteMenu(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    if (e !== false) {
      ElMessage.error('删除失败')
    }
  }
}

const resetForm = () => {
  formRef.value?.resetFields()
  parentIdStack.value = null
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.menu-management {
  padding: 20px;
}
.search-bar {
  margin-bottom: 16px;
}
.toolbar {
  margin-bottom: 16px;
}
.el-form {
  width: 100%;
}

.menu-name-with-icon {
  display: inline-flex;
  align-items: center;
  gap: 6px;
}
.menu-name-with-icon .el-icon {
  font-size: 16px;
}
.icon-hint {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}
</style>