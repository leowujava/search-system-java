<template>
  <el-sub-menu v-if="menu.type === 0" :index="menu.id + ''">
    <template #title>
      <el-icon v-if="menu.icon" class="menu-icon">
        <component :is="resolvedIconComponent" />
      </el-icon>
      <span>{{ menu.name }}</span>
    </template>
    <template v-for="child in menu.children" :key="child.id">
      <menu-content :menu="child" :resolve-icon="resolveIcon" />
    </template>
  </el-sub-menu>
  <el-menu-item v-else-if="menu.type === 1 && menu.visible === 1" :index="menu.path">
    <el-icon v-if="menu.icon" class="menu-icon">
      <component :is="resolvedIconComponent" />
    </el-icon>
    <span>{{ menu.name }}</span>
  </el-menu-item>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  menu: {
    type: Object,
    required: true
  },
  resolveIcon: {
    type: Function,
    default: null
  }
})

const resolvedIconComponent = computed(() => {
  const icon = props.menu?.icon
  if (!icon || !props.resolveIcon) return null
  try {
    return props.resolveIcon(icon)
  } catch {
    return null
  }
})
</script>