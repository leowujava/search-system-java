<template>
  <el-sub-menu v-if="menu.type === 0" :index="menu.id + ''">
    <template #title>
      <el-icon v-if="menu.icon">
        <component :is="iconComponent" />
      </el-icon>
      <span>{{ menu.name }}</span>
    </template>
    <template v-for="child in menu.children" :key="child.id">
      <menu-content :menu="child" :resolveIcon="resolveIcon" />
    </template>
  </el-sub-menu>
  <el-menu-item v-else-if="menu.type === 1 && menu.visible === 1" :index="menu.path">
    <el-icon v-if="menu.icon">
      <component :is="iconComponent" />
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

const iconComponent = computed(() => {
  return props.menu && props.resolveIcon ? props.resolveIcon(props.menu.icon) : null
})
</script>