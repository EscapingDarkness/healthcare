<script setup>
import { onMounted, reactive, ref } from 'vue'
import { fetchOperationLogs } from '@/api/admin'
import { useSessionStore } from '@/stores/session'

const session = useSessionStore()
const logs = ref([])
const errorMessage = ref('')
const filters = reactive({
  operatorId: '',
  operatorRole: '',
  module: '',
  limit: 100
})

const roleOptions = [
  { value: '', label: '全部角色' },
  { value: 'PATIENT', label: '患者' },
  { value: 'ADMIN', label: '管理员' },
  { value: 'SYSTEM', label: '系统' }
]

const moduleOptions = [
  { value: '', label: '全部模块' },
  { value: 'APPOINTMENT', label: '预约' },
  { value: 'SCHEDULE', label: '排班' },
  { value: 'DOCTOR', label: '医生' },
  { value: 'PATIENT', label: '就诊人' }
]

function roleText(role) {
  const mapper = {
    PATIENT: '患者',
    ADMIN: '管理员',
    SYSTEM: '系统'
  }
  return mapper[role] || role || '-'
}

function moduleText(module) {
  const mapper = {
    APPOINTMENT: '预约',
    SCHEDULE: '排班',
    DOCTOR: '医生',
    PATIENT: '就诊人'
  }
  return mapper[module] || module
}

function actionText(action) {
  const mapper = {
    CREATE_PATIENT: '新增就诊人',
    DELETE_PATIENT: '删除就诊人',
    CREATE_APPOINTMENT: '创建预约',
    CANCEL_APPOINTMENT: '取消预约',
    CHECK_IN_APPOINTMENT: '预约签到',
    COMPLETE_APPOINTMENT: '完成就诊',
    MARK_NO_SHOW: '标记爽约',
    CREATE_SCHEDULE: '新增排班',
    UPDATE_SCHEDULE: '修改排班',
    SEND_NOTIFICATION: '发送通知',
    CREATE_DOCTOR: '新增医生',
    UPDATE_DOCTOR: '修改医生',
    DELETE_DOCTOR: '删除医生'
  }
  return mapper[action] || action
}

function buildParams() {
  return {
    operatorId: filters.operatorId || undefined,
    operatorRole: filters.operatorRole || undefined,
    module: filters.module || undefined,
    limit: Number(filters.limit) || 100
  }
}

async function loadLogs() {
  errorMessage.value = ''
  try {
    logs.value = await fetchOperationLogs(session.userId, buildParams())
  } catch (error) {
    errorMessage.value = error.message
  }
}

function resetFilters() {
  Object.assign(filters, {
    operatorId: '',
    operatorRole: '',
    module: '',
    limit: 100
  })
  loadLogs()
}

onMounted(loadLogs)
</script>

<template>
  <section class="page-header">
    <div>
      <p class="eyebrow">管理后台</p>
      <h1>操作日志</h1>
    </div>
  </section>

  <p v-if="errorMessage" class="message error">{{ errorMessage }}</p>

  <section class="panel">
    <form class="log-filter" @submit.prevent="loadLogs">
      <input v-model.trim="filters.operatorId" type="number" min="1" placeholder="操作人ID" />
      <select v-model="filters.operatorRole">
        <option v-for="option in roleOptions" :key="option.value" :value="option.value">
          {{ option.label }}
        </option>
      </select>
      <select v-model="filters.module">
        <option v-for="option in moduleOptions" :key="option.value" :value="option.value">
          {{ option.label }}
        </option>
      </select>
      <input v-model="filters.limit" type="number" min="1" max="500" />
      <button class="primary" type="submit">查询</button>
      <button class="ghost" type="button" @click="resetFilters">重置</button>
    </form>

    <div class="table-wrap">
      <table>
        <thead>
          <tr>
            <th>ID</th>
            <th>操作人</th>
            <th>角色</th>
            <th>模块</th>
            <th>操作</th>
            <th>目标ID</th>
            <th>详情</th>
            <th>时间</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="logs.length === 0">
            <td colspan="8">暂无操作日志</td>
          </tr>
          <tr v-for="log in logs" :key="log.id">
            <td>{{ log.id }}</td>
            <td>{{ log.operatorId || '-' }}</td>
            <td>{{ roleText(log.operatorRole) }}</td>
            <td>{{ moduleText(log.module) }}</td>
            <td>{{ actionText(log.action) }}</td>
            <td>{{ log.targetId || '-' }}</td>
            <td class="detail-cell">{{ log.detail }}</td>
            <td>{{ log.createdAt }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>
