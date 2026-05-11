<script setup>
import { onMounted, reactive, ref } from 'vue'
import { createAdminDoctor, deleteAdminDoctor, fetchAdminDoctors, updateAdminDoctor } from '@/api/admin'
import { fetchDepartments } from '@/api/hospital'
import { useSessionStore } from '@/stores/session'

const session = useSessionStore()
const departments = ref([])
const doctors = ref([])
const selectedDepartmentId = ref('')
const keyword = ref('')
const editingDoctorId = ref(null)
const pendingDeleteDoctor = ref(null)
const errorMessage = ref('')
const form = reactive({
  departmentId: '',
  name: '',
  title: '',
  specialty: '',
  introduction: ''
})

async function loadDepartments() {
  departments.value = await fetchDepartments()
  selectedDepartmentId.value = departments.value[0]?.id || ''
  form.departmentId = selectedDepartmentId.value
}

async function loadDoctors() {
  errorMessage.value = ''
  try {
    doctors.value = await fetchAdminDoctors(session.userId, {
      departmentId: selectedDepartmentId.value || undefined,
      keyword: keyword.value || undefined
    })
  } catch (error) {
    errorMessage.value = error.message
  }
}

function editDoctor(doctor) {
  editingDoctorId.value = doctor.id
  Object.assign(form, {
    departmentId: doctor.departmentId,
    name: doctor.name,
    title: doctor.title,
    specialty: doctor.specialty,
    introduction: doctor.introduction
  })
}

function resetForm() {
  editingDoctorId.value = null
  Object.assign(form, {
    departmentId: selectedDepartmentId.value || '',
    name: '',
    title: '',
    specialty: '',
    introduction: ''
  })
}

async function submit() {
  errorMessage.value = ''
  try {
    const payload = {
      departmentId: Number(form.departmentId),
      name: form.name,
      title: form.title,
      specialty: form.specialty,
      introduction: form.introduction
    }
    if (editingDoctorId.value) {
      await updateAdminDoctor(session.userId, editingDoctorId.value, payload)
    } else {
      await createAdminDoctor(session.userId, payload)
    }
    resetForm()
    await loadDoctors()
  } catch (error) {
    errorMessage.value = error.message
  }
}

function requestDeleteDoctor(doctor) {
  pendingDeleteDoctor.value = doctor
}

function closeDeleteDialog() {
  pendingDeleteDoctor.value = null
}

async function removeDoctor() {
  errorMessage.value = ''
  if (!pendingDeleteDoctor.value) {
    return
  }
  const doctor = pendingDeleteDoctor.value
  try {
    await deleteAdminDoctor(session.userId, doctor.id)
    if (editingDoctorId.value === doctor.id) {
      resetForm()
    }
    closeDeleteDialog()
    await loadDoctors()
  } catch (error) {
    errorMessage.value = error.message
  }
}

async function init() {
  await loadDepartments()
  await loadDoctors()
}

onMounted(init)
</script>

<template>
  <section class="page-header">
    <div>
      <p class="eyebrow">管理后台</p>
      <h1>医生管理</h1>
    </div>
  </section>

  <p v-if="errorMessage" class="message error">{{ errorMessage }}</p>

  <section class="admin-grid">
    <section class="panel">
      <div class="panel-title">
        <h2>医生列表</h2>
      </div>
      <div class="search-row">
        <select v-model="selectedDepartmentId" @change="loadDoctors">
          <option value="">全部科室</option>
          <option v-for="department in departments" :key="department.id" :value="department.id">
            {{ department.name }}
          </option>
        </select>
        <input v-model.trim="keyword" placeholder="按医生姓名搜索" @keyup.enter="loadDoctors" />
        <button type="button" class="ghost" @click="loadDoctors">搜索</button>
      </div>
      <div class="doctor-list">
        <article
          v-for="doctor in doctors"
          :key="doctor.id"
          class="doctor-admin-item"
          :class="{ active: editingDoctorId === doctor.id }"
        >
          <button type="button" class="doctor-admin-main" @click="editDoctor(doctor)">
            <strong>{{ doctor.name }} · {{ doctor.title }}</strong>
            <span>{{ doctor.specialty }}</span>
            <small>{{ doctor.introduction }}</small>
          </button>
        </article>
        <p v-if="doctors.length === 0">暂无医生数据</p>
      </div>
    </section>

    <form class="panel admin-form" @submit.prevent="submit">
      <div class="panel-title">
        <h2>{{ editingDoctorId ? '编辑医生' : '新增医生' }}</h2>
        <div v-if="editingDoctorId" class="form-actions-inline">
          <button
            type="button"
            class="danger subtle-danger center-button"
            @click="requestDeleteDoctor({ id: editingDoctorId, name: form.name })"
          >
            删除
          </button>
          <button type="button" class="ghost" @click="resetForm">取消编辑</button>
        </div>
      </div>
      <label>
        科室
        <select v-model="form.departmentId" required>
          <option v-for="department in departments" :key="department.id" :value="department.id">
            {{ department.name }}
          </option>
        </select>
      </label>
      <label>
        姓名
        <input v-model.trim="form.name" required />
      </label>
      <label>
        职称
        <input v-model.trim="form.title" required placeholder="主任医师 / 副主任医师 / 主治医师" />
      </label>
      <label>
        专长
        <textarea v-model.trim="form.specialty" rows="3" required />
      </label>
      <label>
        简介
        <textarea v-model.trim="form.introduction" rows="5" required />
      </label>
      <button class="primary" type="submit">{{ editingDoctorId ? '保存修改' : '新增医生' }}</button>
    </form>
  </section>

  <Teleport to="body">
    <div v-if="pendingDeleteDoctor" class="modal-backdrop">
      <section class="confirm-dialog">
        <h2>确认删除医生</h2>
        <p>删除后不可恢复。确认删除 {{ pendingDeleteDoctor.name }} 吗？</p>
        <div class="confirm-actions">
          <button type="button" class="ghost center-button" @click="closeDeleteDialog">取消</button>
          <button type="button" class="danger subtle-danger center-button" @click="removeDoctor">确认删除</button>
        </div>
      </section>
    </div>
  </Teleport>
</template>
