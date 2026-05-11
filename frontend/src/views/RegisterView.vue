<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useSessionStore } from '@/stores/session'

const router = useRouter()
const session = useSessionStore()
const errorMessage = ref('')
const form = reactive({
  phone: '',
  email: '',
  password: ''
})

async function submit() {
  errorMessage.value = ''
  try {
    await session.register({
      phone: form.phone || null,
      email: form.email || null,
      password: form.password
    })
    router.push('/')
  } catch (error) {
    errorMessage.value = error.message
  }
}
</script>

<template>
  <section class="auth-page">
    <form class="panel auth-card" @submit.prevent="submit">
      <div>
        <p class="eyebrow">患者注册</p>
        <h1>患者注册</h1>
      </div>
      <p v-if="errorMessage" class="message error">{{ errorMessage }}</p>
      <label>
        手机号
        <input v-model.trim="form.phone" placeholder="13800000000" />
      </label>
      <label>
        邮箱
        <input v-model.trim="form.email" type="email" placeholder="name@example.com" />
      </label>
      <label>
        密码
        <input v-model="form.password" type="password" required />
      </label>
      <button class="primary" type="submit">注册并进入</button>
      <RouterLink class="text-link" to="/login">已有账号，去登录</RouterLink>
    </form>
  </section>
</template>
