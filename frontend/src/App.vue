<template>
  <div class="app-shell">
    <aside class="sidebar">
      <div class="brand">
        <span class="brand-mark">H</span>
        <span>Healthcare</span>
      </div>
      <nav class="nav">
        <RouterLink v-if="!session.isAdmin" to="/">预约挂号</RouterLink>
        <RouterLink v-if="!session.isAdmin" to="/appointments">我的预约</RouterLink>
        <RouterLink v-if="session.isAdmin" to="/admin">数据统计</RouterLink>
        <RouterLink v-if="session.isAdmin" to="/admin/schedules">排班管理</RouterLink>
        <RouterLink v-if="session.isAdmin" to="/admin/doctors">医生管理</RouterLink>
        <RouterLink v-if="session.isAdmin" to="/admin/appointments">通知管理</RouterLink>
        <RouterLink v-if="session.isAdmin" to="/admin/operation-logs">操作日志</RouterLink>
      </nav>
      <button v-if="session.isLoggedIn" type="button" class="logout-button" @click="logout">退出</button>
    </aside>

    <main class="main">
      <RouterView />
    </main>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useSessionStore } from '@/stores/session'

const router = useRouter()
const session = useSessionStore()

function logout() {
  session.logout()
  router.push('/login')
}
</script>
