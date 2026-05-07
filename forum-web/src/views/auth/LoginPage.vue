<script setup lang="ts">
import { useUserStore } from '@/stores/user'
import { useRouter, useRoute } from 'vue-router'
import { ref } from 'vue'

const userStore = useUserStore()
const router = useRouter()
const route = useRoute()
const loading = ref(false)
const form = ref({ userAccount: '', userPassword: '' })

const handleLogin = async () => {
  loading.value = true
  try {
    await userStore.login(form.value.userAccount, form.value.userPassword)
    const redirect = (route.query.redirect as string) || '/'
    router.push(redirect)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <el-card class="login-card" shadow="hover">
      <template #header><h2 style="text-align:center;margin:0">登录码上校园</h2></template>
      <el-form :model="form" @submit.prevent="handleLogin" label-position="top">
        <el-form-item label="账号">
          <el-input v-model="form.userAccount" placeholder="请输入账号" prefix-icon="User" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.userPassword" type="password" placeholder="请输入密码" prefix-icon="Lock" show-password />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" native-type="submit" :loading="loading" style="width:100%">登录</el-button>
        </el-form-item>
        <div style="text-align:center">
          还没有账号？<router-link to="/register">立即注册</router-link>
        </div>
      </el-form>
    </el-card>
  </div>
</template>

<style scoped>
.login-page { display: flex; justify-content: center; align-items: center; min-height: 80vh; }
.login-card { width: 420px; }
</style>
