<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useHospitalStore } from '@/stores/hospital'
import { useSessionStore } from '@/stores/session'

const hospital = useHospitalStore()
const session = useSessionStore()
const selectedPatientId = ref(null)
const errorMessage = ref('')
const successAppointment = ref(null)
const departmentKeyword = ref('')
const doctorKeyword = ref('')
const patientForm = reactive({
  name: '',
  idCard: '',
  phone: ''
})

const canSubmit = computed(() => selectedPatientId.value && hospital.selectedScheduleId)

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

async function loadInitialData() {
  errorMessage.value = ''
  try {
    await hospital.loadDepartments()
    if (hospital.selectedDepartmentId) {
      await hospital.selectDepartment(hospital.selectedDepartmentId)
    }
    await hospital.loadPatients(session.userId)
  } catch (error) {
    errorMessage.value = error.message
  }
}

async function addPatient() {
  errorMessage.value = ''
  try {
    await hospital.addPatient({
      userId: session.userId,
      ...patientForm
    })
    Object.assign(patientForm, { name: '', idCard: '', phone: '' })
    if (!selectedPatientId.value && hospital.patients.length > 0) {
      selectedPatientId.value = hospital.patients[0].id
    }
  } catch (error) {
    errorMessage.value = error.message
  }
}

async function searchDepartmentList() {
  errorMessage.value = ''
  try {
    await hospital.searchDepartments(departmentKeyword.value)
  } catch (error) {
    errorMessage.value = error.message
  }
}

async function searchDoctorList() {
  errorMessage.value = ''
  try {
    await hospital.searchDoctors(doctorKeyword.value)
  } catch (error) {
    errorMessage.value = error.message
  }
}

async function submitAppointment() {
  errorMessage.value = ''
  successAppointment.value = null
  try {
    successAppointment.value = await hospital.submitAppointment({
      userId: session.userId,
      patientId: selectedPatientId.value,
      scheduleId: hospital.selectedScheduleId
    })
  } catch (error) {
    errorMessage.value = error.message
  }
}

onMounted(loadInitialData)
</script>

<template>
  <section class="page-header">
    <div>
      <p class="eyebrow">预约挂号</p>
      <h1>在线预约挂号</h1>
    </div>
  </section>

  <p v-if="errorMessage" class="message error">{{ errorMessage }}</p>
  <section v-if="successAppointment" class="message success">
    <strong>预约成功</strong>
    <span>预约号：{{ successAppointment.appointmentNo }}</span>
    <span>{{ successAppointment.departmentName }} / {{ successAppointment.doctorName }} / {{ successAppointment.visitDate }} {{ periodText(successAppointment.period) }}</span>
    <span>请携带有效身份证件，按预约时段提前15分钟到院取号。</span>
  </section>

  <section class="registration-layout">
    <section class="panel">
      <div class="panel-title">
        <h2>选择科室</h2>
      </div>
      <div class="search-row">
        <input v-model.trim="departmentKeyword" placeholder="按科室名称搜索" @keyup.enter="searchDepartmentList" />
        <button type="button" class="ghost" @click="searchDepartmentList">搜索</button>
      </div>
      <div class="department-list">
        <button
          v-for="department in hospital.departments"
          :key="department.id"
          type="button"
          :class="{ active: hospital.selectedDepartmentId === department.id }"
          @click="hospital.selectDepartment(department.id)"
        >
          <strong>{{ department.name }}</strong>
          <span>{{ department.description }}</span>
        </button>
      </div>
    </section>

    <section class="panel">
      <div class="panel-title">
        <h2>选择医生</h2>
      </div>
      <div class="search-row">
        <input v-model.trim="doctorKeyword" placeholder="按医生姓名搜索" @keyup.enter="searchDoctorList" />
        <button type="button" class="ghost" @click="searchDoctorList">搜索</button>
      </div>
      <div class="doctor-list">
        <button
          v-for="doctor in hospital.doctors"
          :key="doctor.id"
          type="button"
          :class="{ active: hospital.selectedDoctorId === doctor.id }"
          @click="hospital.selectDoctor(doctor.id)"
        >
          <strong>{{ doctor.name }} · {{ doctor.title }}</strong>
          <span>{{ doctor.specialty }}</span>
          <small>{{ doctor.introduction }}</small>
        </button>
      </div>
    </section>

    <section class="panel wide-panel">
      <div class="panel-title">
        <h2>选择号源</h2>
      </div>
      <div class="schedule-grid">
        <button
          v-for="schedule in hospital.schedules"
          :key="schedule.id"
          type="button"
          :disabled="schedule.status !== 'AVAILABLE'"
          :class="{ active: hospital.selectedScheduleId === schedule.id }"
          @click="hospital.selectSchedule(schedule.id)"
        >
          <strong>{{ schedule.workDate }} {{ periodText(schedule.period) }}</strong>
          <span>{{ statusText(schedule.status) }}</span>
          <small>剩余 {{ schedule.availableQuota }} / {{ schedule.totalQuota }}</small>
        </button>
      </div>
    </section>

    <section class="panel wide-panel">
      <div class="panel-title">
        <h2>选择就诊人</h2>
      </div>
      <div class="patient-list">
        <label v-for="patient in hospital.patients" :key="patient.id">
          <input v-model="selectedPatientId" type="radio" name="patient" :value="patient.id" />
          <span>{{ patient.name }} {{ patient.phone }} {{ patient.idCard }}</span>
        </label>
      </div>

      <form class="inline-form" @submit.prevent="addPatient">
        <input v-model.trim="patientForm.name" required placeholder="姓名" />
        <input v-model.trim="patientForm.idCard" required placeholder="身份证号" />
        <input v-model.trim="patientForm.phone" required placeholder="手机号" />
        <button type="submit" class="ghost">添加就诊人</button>
      </form>

      <button class="primary submit-button" type="button" :disabled="!canSubmit" @click="submitAppointment">
        提交预约
      </button>
    </section>
  </section>
</template>
