<script setup>
import { onMounted, ref } from 'vue'
import {
  checkInAppointment,
  completeAppointment,
  fetchAdminAppointments,
  sendAppointmentNotification
} from '@/api/admin'
import { useSessionStore } from '@/stores/session'

const session = useSessionStore()
const appointments = ref([])
const errorMessage = ref('')

function periodText(period) {
  return period === 'AM' ? '上午' : '下午'
}

function statusText(status) {
  const normalizedStatus = String(status || '').toUpperCase()
  const mapper = {
    BOOKED: '待就诊',
    CANCELLED: '已取消',
    CHECKED_IN: '已签到',
    NO_SHOW: '爽约',
    COMPLETED: '已完成'
  }
  return mapper[normalizedStatus] || status
}

async function loadAppointments() {
  errorMessage.value = ''
  try {
    appointments.value = await fetchAdminAppointments(session.userId)
  } catch (error) {
    errorMessage.value = error.message
  }
}

async function sendNotification(id) {
  errorMessage.value = ''
  try {
    await sendAppointmentNotification(session.userId, id)
    await loadAppointments()
  } catch (error) {
    errorMessage.value = error.message
  }
}

async function checkIn(id) {
  errorMessage.value = ''
  try {
    await checkInAppointment(session.userId, id)
    await loadAppointments()
  } catch (error) {
    errorMessage.value = error.message
  }
}

async function complete(id) {
  errorMessage.value = ''
  try {
    await completeAppointment(session.userId, id)
    await loadAppointments()
  } catch (error) {
    errorMessage.value = error.message
  }
}

onMounted(loadAppointments)
</script>

<template>
  <section class="page-header">
    <div>
      <p class="eyebrow">管理后台</p>
      <h1>预约管理</h1>
    </div>
  </section>

  <p v-if="errorMessage" class="message error">{{ errorMessage }}</p>

  <section class="panel">
    <div class="table-wrap">
      <table>
        <thead>
          <tr>
            <th>预约号</th>
            <th>就诊人</th>
            <th>手机号</th>
            <th>科室</th>
            <th>医生</th>
            <th>日期</th>
            <th>时段</th>
            <th>状态</th>
            <th>通知</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="appointments.length === 0">
            <td colspan="10">暂无预约记录</td>
          </tr>
          <tr v-for="appointment in appointments" :key="appointment.id">
            <td>{{ appointment.appointmentNo }}</td>
            <td>{{ appointment.patientName }}</td>
            <td>{{ appointment.patientPhone }}</td>
            <td>{{ appointment.departmentName }}</td>
            <td>{{ appointment.doctorName }}</td>
            <td>{{ appointment.visitDate }}</td>
            <td>{{ periodText(appointment.period) }}</td>
            <td>{{ statusText(appointment.status) }}</td>
            <td>{{ appointment.notificationSent ? '已发送' : '未发送' }}</td>
            <td class="row-actions">
              <button
                type="button"
                class="ghost"
                :disabled="appointment.notificationSent"
                @click="sendNotification(appointment.id)"
              >
                发送通知
              </button>
              <button
                v-if="appointment.status === 'BOOKED'"
                type="button"
                class="primary"
                @click="checkIn(appointment.id)"
              >
                签到
              </button>
              <button
                v-if="appointment.status === 'CHECKED_IN'"
                type="button"
                class="primary"
                @click="complete(appointment.id)"
              >
                完成就诊
              </button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>
