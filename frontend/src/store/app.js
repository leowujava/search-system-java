import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useAppStore = defineStore('app', () => {
  const sidebarOpened = ref(true)
  const collapsed = ref(false)

  const toggleSidebar = () => {
    sidebarOpened.value = !sidebarOpened.value
  }

  const collapseSidebar = () => {
    collapsed.value = !collapsed.value
  }

  return {
    sidebarOpened, collapsed,
    toggleSidebar, collapseSidebar
  }
})