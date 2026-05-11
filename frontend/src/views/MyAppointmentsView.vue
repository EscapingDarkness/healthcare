<script setup>
import { onMounted, ref } from 'vue'
import { useHospitalStore } from '@/stores/hospital'
import { useSessionStore } from '@/stores/session'

const hospital = useHospitalStore()
const session = useSessionStore()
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
    await hospital.loadAppointments(session.userId)
  } catch (error) {
    errorMessage.value = error.message
  }
}

async function cancel(id) {
  errorMessage.value = ''
  try {
    await hospital.cancelAppointment(session.userId, id)
  } catch (error) {
    errorMessage.value = error.message
  }
}

onMounted(loadAppointments)
</script>

<template>
  <section class="page-header">
    <div>
      <p class="eyebrow">预约记录</p>
      <h1>我的预约记录</h1>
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
            <th>科室</th>
            <th>医生</th>
            <th>日期</th>
            <th>时段</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="hospital.appointments.length === 0">
            <td colspan="8">暂无预约记录</td>
          </tr>
          <tr v-for="appointment in hospital.appointments" :key="appointment.id">
            <td>{{ appointment.appointmentNo }}</td>
            <td>{{ appointment.patientName }}</td>
            <td>{{ appointment.departmentName }}</td>
            <td>{{ appointment.doctorName }} · {{ appointment.doctorTitle }}</td>
            <td>{{ appointment.visitDate }}</td>
            <td>{{ periodText(appointment.period) }}</td>
            <td>{{ statusText(appointment.status) }}</td>
            <td>
              <button
                v-if="appointment.status === 'BOOKED'"
                type="button"
                class="danger"
                @click="cancel(appointment.id)"
              >
                取消预约
              </button>
              <span v-else>-</span>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>
