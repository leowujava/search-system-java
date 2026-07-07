<template>
  <div class="app-wrapper">
    <div class="sidebar-container">
      <div class="logo">
        <span>Search System</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        :collapse="collapsed"
        :unique-opened="true"
        router
      >
        <template v-for="menu in menus" :key="menu.id">
          <menu-content :menu="menu" :resolveIcon="resolveIcon" />
        </template>
      </el-menu>
    </div>
    <div class="main-container">
      <div class="navbar">
        <div class="breadcrumb">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>系统管理</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="user-info">
          <el-dropdown trigger="click">
            <span class="dropdown-link">
              {{ userStore.userInfo?.nickname || '管理员' }}
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="goProfile">个人中心</el-dropdown-item>
                <el-dropdown-item @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
      <el-main>
        <router-view />
      </el-main>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { useAppStore } from '@/store/app'
import { ElMessageBox } from 'element-plus'
import {
  HomeFilled, Menu, Search, Monitor, User, Document, Tools, ArrowDown,
  Connection, Setting, Timer, Files, List, Folder, FolderOpened
} from '@element-plus/icons-vue'
import MenuContent from './MenuContent.vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()
const appStore = useAppStore()

const menus = computed(() => userStore.menus)
const activeMenu = computed(() => route.path)
const collapsed = computed(() => appStore.collapsed)
const mainContent = ''

const iconMap = {
  dashboard: HomeFilled,
  system: Menu,
  search: Search,
  monitor: Monitor,
  user: User,
  document: Document,
  tools: Tools,
  'home-filled': HomeFilled,
  'home_filled': HomeFilled,
  'homefilled': HomeFilled,
  'menu': Menu,
  'link': Connection,
  'Link': Connection,
  'setting': Setting,
  'timer': Timer,
  'files': Files,
  'Role': Tools,
  'role': Tools,
  'roleManagement': Tools,
  List: List,
  folder: Folder,
  'folder-open': FolderOpened,
  'arrow-down': ArrowDown
}

const resolveIcon = (icon) => {
  return iconMap[icon] || null
}

const goProfile = () => {
  router.push('/profile')
}

const handleLogout = async () => {
  await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  })
  await userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.app-wrapper {
  display: flex;
  height: 100vh;
  width: 100%;
}
.sidebar-container {
  width: 210px;
  background-color: #304156;
  transition: width 0.3s;
  overflow-x: hidden;
}
.sidebar-container.is-collapsed {
  width: 64px;
}
.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  font-weight: bold;
  background-color: #2b2f3a;
}
.main-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.navbar {
  height: 50px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0,21,41,0.08);
}
.user-info .dropdown-link {
  cursor: pointer;
  display: flex;
  align-items: center;
}
.tags-view-container {
  height: 34px;
  background: #fff;
  border-bottom: 1px solid #d8dce5;
}
.tags-view-wrapper {
  padding: 5px 10px;
}
.tag {
  display: inline-block;
  padding: 2px 8px;
  font-size: 12px;
  line-height: 20px;
  background: #e9eef3;
  border-radius: 2px;
  margin-right: 5px;
}
.tag.active {
  background: #409EFF;
  color: #fff;
}
.el-main {
  flex: 1;
  padding: 0;
  overflow-y: auto;
}
:deep(.el-menu) {
  border-right: none;
}
</style>