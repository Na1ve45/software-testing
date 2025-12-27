/**
 * 应用根组件：包含导航与路由视图
 */
<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { api } from './api'

const router = useRouter()
const me = ref(null)

async function loadMe() {
  const token = localStorage.getItem('token')
  if (!token) {
    me.value = null
    return
  }
  try {
    me.value = await api.me()
  } catch {
    me.value = null
  }
}

function logout() {
  api.clearToken()
  me.value = null
  router.push('/login')
}

onMounted(loadMe)
router.afterEach(loadMe)
</script>

<template>
  <nav class="nav">
    <router-link to="/" class="brand">智慧健康管理</router-link>
    <div class="links">
      <router-link to="/">仪表盘</router-link>
      <router-link to="/manage">管理</router-link>
      <router-link to="/upload">图片识别</router-link>
      <router-link v-if="!me" to="/login">登录</router-link>
      <span v-else class="user">欢迎，{{ me.username }}</span>
      <button v-if="me" class="logout" @click="logout">退出登录</button>
    </div>
  </nav>
  <main class="content">
    <router-view />
  </main>
  <footer class="footer">© 2025 健康平台</footer>
</template>

<style scoped>
.nav {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  border-bottom: 1px solid #e5e7eb;
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  background: #fff;
  z-index: 1000;
}
.content {
  padding-top: 72px;
}
.links {
  display: flex;
  align-items: center;
  gap: 12px;
}
.links a {
  text-decoration: none;
  color: #111827;
}
.brand {
  font-weight: bold;
}
.user {
  color: #374151;
}
.logout {
  padding: 6px 10px;
  border: none;
  border-radius: 4px;
  background: #ef4444;
  color: #fff;
  cursor: pointer;
}
.footer {
  padding: 16px;
  text-align: center;
  color: #6b7280;
}
</style>
