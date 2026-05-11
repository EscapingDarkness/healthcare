<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { createAdminSchedule, fetchAdminSchedules, updateAdminSchedule } from '@/api/admin'
import { fetchDepartments, fetchDoctors } from '@/api/hospital'
import { useSessionStore } from '@/stores/session'

const session = useSessionStore()
const departments = ref([])
const doctors = ref([])
const schedules = ref([])
const selectedDepartmentId = ref(null)
const selectedDoctorId = ref(null)
const editingScheduleId = ref(null)
const errorMessage = ref('')
const form = reactive({
  workDate: '',
  period: 'AM',
  totalQuota: 10,
  status: 'AVAILABLE'
})

const selectedDoctor = computed(() => doctors.value.find((item) => item.id === selectedDoctorId.value))

function periodText(period) {
  return period === 'AM' ? '上午' : '下午'
}

function statusText(status) {
  const mapper = {
    AVAILABLE: '可预约',
    FULL: '已约满',
    STOPPED: '停诊',
    EXPIRED: '停止预约'
  }
  return mapper[status] || status
}

async function loadDepartments() {
  departments.value = await fetchDepartments()
  selectedDepartmentId.value = departments.value[0]?.id || null
  if (selectedDepartmentId.value) {
    await changeDepartment()
  }
}

async function changeDepartment() {
  doctors.value = await fetchDoctors(selectedDepartmentId.value)
  selectedDoctorId.value = doctors.value[0]?.id || null
  await loadSchedules()
}

async function loadSchedules() {
  if (!selectedDoctorId.value) {
    schedules.value = []
    return
  }
  schedules.value = await fetchAdminSchedules(session.userId, { doctorId: selectedDoctorId.value })
}

function editSchedule(schedule) {
  editingScheduleId.value = schedule.id
  Object.assign(form, {
    workDate: schedule.workDate,
    period: schedule.period,
    totalQuota: schedule.totalQuota,
    status: schedule.status
  })
}

function resetForm() {
  editingScheduleId.value = null
  Object.assign(form, {
    workDate: '',
    period: 'AM',
    totalQuota: 10,
    status: 'AVAILABLE'
  })
}

async function submit() {
  errorMessage.value = ''
  try {
    if (editingScheduleId.value) {
      await updateAdminSchedule(session.userId, editingScheduleId.value, {
        totalQuota: Number(form.totalQuota),
        status: form.status
      })
    } else {
      await createAdminSchedule(session.userId, {
        doctorId: selectedDoctorId.value,
        workDate: form.workDate,
        period: form.period,
        totalQuota: Number(form.totalQuota),
        status: form.status
      })
    }
    resetForm()
    await loadSchedules()
  } catch (error) {
    errorMessage.value = error.message
  }
}

onMounted(loadDepartments)
</script>

<template>
  <section class="page-header">
    <div>
      <p class="eyebrow">管理后台</p>
      <h1>医生排班管理</h1>
    </div>
  </section>

  <p v-if="errorMessage" class="message error">{{ errorMessage }}</p>

  <section class="admin-grid">
    <section class="panel">
      <div class="panel-title">
        <h2>选择医生</h2>
      </div>
      <label>
        科室
        <select v-model="selectedDepartmentId" @change="changeDepartment">
          <option v-for="department in departments" :key="department.id" :value="department.id">
            {{ department.name }}
          </option>
        </select>
      </label>
      <label>
        医生
        <select v-model="selectedDoctorId" @change="loadSchedules">
          <option v-for="doctor in doctors" :key="doctor.id" :value="doctor.id">
            {{ doctor.name }} · {{ doctor.title }}
          </option>
        </select>
      </label>
      <p v-if="selectedDoctor" class="hint">{{ selectedDoctor.specialty }}</p>
    </section>

    <form class="panel admin-form" @submit.prevent="submit">
      <div class="panel-title">
        <h2>{{ editingScheduleId ? '编辑排班' : '新增排班' }}</h2>
        <button v-if="editingScheduleId" type="button" class="ghost" @click="resetForm">取消编辑</button>
      </div>
      <label>
        日期
        <input v-model="form.workDate" type="date" :disabled="Boolean(editingScheduleId)" required />
      </label>
      <label>
        时段
        <select v-model="form.period" :disabled="Boolean(editingScheduleId)">
          <option value="AM">上午</option>
          <option value="PM">下午</option>
        </select>
      </label>
      <label>
        总号源数
        <input v-model="form.totalQuota" type="number" min="0" required />
      </label>
      <label>
        状态
        <select v-model="form.status">
          <option value="AVAILABLE">可预约</option>
          <option value="FULL">已约满</option>
          <option value="STOPPED">停诊</option>
          <option value="EXPIRED">停止预约</option>
        </select>
      </label>
      <button class="primary" type="submit">{{ editingScheduleId ? '保存修改' : '新增排班' }}</button>
    </form>

    <section class="panel wide-panel">
      <div class="panel-title">
        <h2>排班列表</h2>
      </div>
      <div class="table-wrap">
        <table>
          <thead>
            <tr>
              <th>日期</th>
              <th>时段</th>
              <th>总号源</th>
              <th>已预约</th>
              <th>状态</th>
              <th>操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-if="schedules.length === 0">
              <td colspan="6">暂无排班</td>
            </tr>
            <tr v-for="schedule in schedules" :key="schedule.id">
              <td>{{ schedule.workDate }}</td>
              <td>{{ periodText(schedule.period) }}</td>
              <td>{{ schedule.totalQuota }}</td>
              <td>{{ schedule.bookedQuota }}</td>
              <td>{{ statusText(schedule.status) }}</td>
              <td><button type="button" class="ghost" @click="editSchedule(schedule)">编辑</button></td>
            </tr>
          </tbody>
        </table>
      </div>
    </section>
  </section>
</template>
