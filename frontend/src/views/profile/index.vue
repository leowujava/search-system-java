<template>
  <div class="profile-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>个人中心</span>
        </div>
      </template>

      <el-tabs v-model="activeTab">
        <el-tab-pane label="基本信息" name="info">
          <el-form :model="userInfo" label-width="100px" style="max-width: 500px; margin-top: 20px;">
            <el-form-item label="用户名">
              <el-input v-model="userInfo.username" disabled />
            </el-form-item>
            <el-form-item label="昵称">
              <el-input v-model="userInfo.nickname" />
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="userInfo.email" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="userInfo.phone" />
            </el-form-item>
            <el-form-item label="角色">
              <el-tag v-for="role in userInfo.roles" :key="role" style="margin-right: 8px;">
                {{ role }}
              </el-tag>
              <span v-if="!userInfo.roles?.length">暂无角色</span>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveInfo">保存修改</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>

        <el-tab-pane label="修改密码" name="password">
          <el-form :model="pwdForm" label-width="100px" style="max-width: 500px; margin-top: 20px;">
            <el-form-item label="原密码">
              <el-input v-model="pwdForm.oldPwd" type="password" show-password placeholder="请输入原密码" />
            </el-form-item>
            <el-form-item label="新密码">
              <el-input v-model="pwdForm.newPwd" type="password" show-password placeholder="请输入新密码" />
            </el-form-item>
            <el-form-item label="确认密码">
              <el-input v-model="pwdForm.confirmPwd" type="password" show-password placeholder="请再次输入新密码" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="submitChangePwd">确认修改</el-button>
            </el-form-item>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import request from '@/utils/request'
import { useUserStore } from '@/store/user'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const activeTab = ref('info')
const userInfo = ref({})
const changeInfoLoading = ref(false)
const pwdForm = ref({
  oldPwd: '',
  newPwd: '',
  confirmPwd: ''
})
const pwdLoading = ref(false)

const loadUserInfo = async () => {
  try {
    const res = await request.get('/user/info')
    userInfo.value = res.data || {}
  } catch (e) {
    console.error('Get user info failed:', e)
  }
}

const saveInfo = async () => {
  changeInfoLoading.value = true
  try {
    await request.put('/user/edit', {
      id: userInfo.value.id,
      nickname: userInfo.value.nickname,
      email: userInfo.value.email,
      phone: userInfo.value.phone
    })
    ElMessage.success('保存成功')
  } catch (e) {
    console.error('Save failed:', e)
    ElMessage.error('保存失败')
  } finally {
    changeInfoLoading.value = false
  }
}

const submitChangePwd = async () => {
  if (!pwdForm.value.oldPwd) {
    ElMessage.warning('请输入原密码')
    return
  }
  if (!pwdForm.value.newPwd) {
    ElMessage.warning('请输入新密码')
    return
  }
  if (pwdForm.value.newPwd !== pwdForm.value.confirmPwd) {
    ElMessage.warning('两次输入的新密码不一致')
    return
  }
  pwdLoading.value = true
  try {
    await request.post('/user/changePwd', null, {
      params: { oldPwd: pwdForm.value.oldPwd, newPwd: pwdForm.value.newPwd }
    })
    ElMessage.success('密码修改成功')
    pwdForm.value = { oldPwd: '', newPwd: '', confirmPwd: '' }
  } catch (e) {
    console.error('Change password failed:', e)
  } finally {
    pwdLoading.value = false
  }
}

onMounted(() => {
  loadUserInfo()
})
</script>

<style scoped>
.profile-container {
  padding: 20px;
}
.card-header {
  font-size: 16px;
  font-weight: bold;
}
</style>