<template>
  <div class="icon-selector">
    <el-popover
      :visible="popoverVisible"
      placement="bottom"
      :width="520"
      trigger="click"
      @show="onPopoverShow"
      @hide="onPopoverHide"
    >
      <template #reference>
        <div class="input-wrapper" @click="popoverVisible = !popoverVisible">
          <el-icon v-if="modelValue" :size="20">
            <component :is="iconNameToComponent(modelValue)" />
          </el-icon>
          <span v-else class="input-placeholder">
            请选择图标
          </span>
          <span class="current-name">{{ modelValue || '' }}</span>
          <el-icon class="input-arrow" :size="14">
            <arrow-down />
          </el-icon>
        </div>
      </template>

      <div class="popover-content">
        <el-input
          v-model="searchText"
          @input="handleSearch"
          placeholder="搜索图标名称"
          clearable
          prefix-icon="Search"
          class="search-input"
        />

        <div class="icon-grid">
          <div
            v-for="iconItem in filteredIcons"
            :key="iconItem.name"
            class="icon-item"
            :class="{ selected: modelValue === iconItem.name }"
            @click="selectIcon(iconItem.name)"
          >
            <el-icon :size="24">
              <component :is="iconNameToComponent(iconItem.name)" />
            </el-icon>
            <span class="icon-name">{{ iconItem.name }}</span>
          </div>
        </div>

        <div v-if="filteredIcons.length === 0" class="no-result">
          未找到匹配的图标
        </div>
      </div>
    </el-popover>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { iconList } from '@/data/icons.js'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

const props = defineProps({
  modelValue: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['update:modelValue'])

const popoverVisible = ref(false)
const searchText = ref('')
const filteredIcons = ref(iconList)

function capitalizeForIcon(name) {
  return name.split('-').map(seg => seg.charAt(0).toUpperCase() + seg.slice(1)).join('')
}

const iconMap = reactive({})
iconList.forEach(item => {
  const key = capitalizeForIcon(item.name)
  iconMap[item.name] = ElementPlusIconsVue[key] || null
})

function iconNameToComponent(name) {
  return iconMap[name] || null
}

function selectIcon(name) {
  emit('update:modelValue', name)
  popoverVisible.value = false
}

function handleSearch() {
  if (!searchText.value) {
    filteredIcons.value = iconList
    return
  }
  const keyword = searchText.value.toLowerCase()
  filteredIcons.value = iconList.filter(item => item.name.toLowerCase().includes(keyword))
}

function onPopoverShow() {
  searchText.value = ''
  filteredIcons.value = iconList
}

function onPopoverHide() {
  searchText.value = ''
}
</script>

<style scoped>
.icon-selector {
  width: 100%;
}

.input-wrapper {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 6px 12px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  cursor: pointer;
  transition: border-color 0.2s;
  min-height: 32px;
}

.input-wrapper:hover {
  border-color: #c0c4cc;
}

.input-placeholder {
  color: #c0c4cc;
  font-size: 14px;
}

.current-name {
  color: #606266;
  font-size: 14px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  flex: 1;
  min-width: 60px;
}

.input-arrow {
  color: #c0c4cc;
  transition: transform 0.2s;
}

.popover-content {
  display: flex;
  flex-direction: column;
  max-height: 400px;
}

.search-input {
  margin-bottom: 12px;
}

.icon-grid {
  display: grid;
  grid-template-columns: repeat(8, 1fr);
  gap: 8px;
  max-height: 340px;
  overflow-y: auto;
  padding: 4px;
}

.icon-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 4px;
  padding: 8px 4px;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
  border: 1px solid #ebeef5;
  background: #fff;
}

.icon-item:hover {
  background: #f5f7fa;
  border-color: #409eff;
  color: #409eff;
}

.icon-item.selected {
  background: #ecf5ff;
  border-color: #409eff;
  color: #409eff;
}

.icon-name {
  font-size: 11px;
  color: #606266;
  text-align: center;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  width: 100%;
}

.no-result {
  text-align: center;
  padding: 40px 0;
  color: #909399;
  font-size: 14px;
}
</style>