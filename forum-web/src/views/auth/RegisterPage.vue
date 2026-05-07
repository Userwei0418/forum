<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import request from '@/api/client'

const router = useRouter()
const loading = ref(false)
const form = ref({ userAccount: '', userPassword: '', confirmPassword: '', userName: '' })

const handleRegister = async () => {
  if (form.value.userPassword !== form.value.confirmPassword) {
    ElMessage.warning('两次密码不一致')
    return
  }
  loading.value = true
  try {
    await request.post('/user/register', {
      userAccount: form.value.userAccount,
      userPassword: form.value.userPassword,
      checkPassword: form.value.confirmPassword,
      userName: form.value.userName,
    })
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="register-page">
    <el-card class="register-card" shadow="hover">
      <template #header><h2 style="text-align:center;margin:0">注册码上校园</h2></template>
      <el-form :model="form" @submit.prevent="handleRegister" label-position="top">
        <el-form-item label="账号">
          <el-input v-model="form.userAccount" placeholder="请输入账号" prefix-icon="User" />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="form.userName" placeholder="请输入昵称" prefix-icon="UserFilled" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.userPassword" type="password" placeholder="请输入密码" prefix-icon="Lock" show-password />
        </el-form-item>
        <el-form-item label="确认密码">
          <el-input v-model="form.confirmPassword" type="password" placeholder="请再次输入密码" prefix-icon="Lock" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" native-type="submit" :loading="loading" style="width:100%">注册</el-button>
        </el-form-item>
        <div style="text-align:center">
          已有账号？<router-link to="/login">去登录</router-link>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<style scoped>
.register-page { display: flex; justify-content: center; align-items: center; min-height: 80vh; }
.register-card { width: 420px; }
</style>
