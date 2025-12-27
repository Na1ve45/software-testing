/**
 * 登录与注册页面
 */
<script setup>
import { ref } from 'vue'
import { api } from '../api'
import { useRouter } from 'vue-router'

const router = useRouter()
const mode = ref('login')
const loginForm = ref({ username: '', password: '' })
const registerForm = ref({ username: '', password: '', targetCaloriesPerDay: 2000, weightKg: 60 })
const error = ref('')

async function doLogin() {
  try {
    const resp = await api.login(loginForm.value)
    api.setToken(resp.token)
    await router.push('/')
  } catch (e) {
    error.value = '登录失败，请检查用户名或密码'
  }
}

async function doRegister() {
  try {
    const resp = await api.register(registerForm.value)
    api.setToken(resp.token)
    await router.push('/')
  } catch (e) {
    error.value = '注册失败，可能是用户名已存在'
  }
}
</script>

<template>
  <div class="container">
    <h1>用户登录/注册</h1>
    <div class="tabs">
      <button :class="{active: mode==='login'}" @click="mode='login'">登录</button>
      <button :class="{active: mode==='register'}" @click="mode='register'">注册</button>
    </div>
    <div v-if="mode==='login'" class="card">
      <input v-model="loginForm.username" placeholder="用户名" />
      <input v-model="loginForm.password" placeholder="密码" type="password" />
      <button @click="doLogin">登录</button>
    </div>
    <div v-else class="card">
      <input v-model="registerForm.username" placeholder="用户名" />
      <input v-model="registerForm.password" placeholder="密码" type="password" />
      <input type="number" v-model="registerForm.targetCaloriesPerDay" min="0" step="1" placeholder="每日目标卡路里" />
      <input type="number" v-model="registerForm.weightKg" min="0" step="0.1" placeholder="当前体重(kg)" />
      <button @click="doRegister">注册</button>
    </div>
    <p v-if="error" class="error">{{ error }}</p>
  </div>
</template>

<style scoped>
.container { max-width: 420px; margin: 0 auto; padding: 24px; }
.tabs button { margin-right: 8px; }
.tabs .active { font-weight: bold; }
.card { border: 1px solid #e5e7eb; border-radius: 8px; padding: 16px; }
input { display: block; width: 100%; margin: 8px 0; padding: 8px; }
button { padding: 8px 12px; }
.error { color: #b91c1c; margin-top: 8px; }
</style>

