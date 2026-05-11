<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useSessionStore } from '@/stores/session'

const router = useRouter()
const session = useSessionStore()
const errorMessage = ref('')
const form = reactive({
  account: '',
  password: ''
})

async function submit() {
  errorMessage.value = ''
  try {
    await session.login({
      account: form.account,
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
        <p class="eyebrow">患者登录</p>
        <h1>患者登录</h1>
      </div>
      <p v-if="errorMessage" class="message error">{{ errorMessage }}</p>
      <label>
        手机号或邮箱
        <input v-model.trim="form.account" required />
      </label>
      <label>
        密码
        <input v-model="form.password" type="password" required />
      </label>
      <button class="primary" type="submit">登录</button>
      <RouterLink class="text-link" to="/register">没有账号，去注册</RouterLink>
    </form>
  </section>
</template>
