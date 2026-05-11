import { defineStore } from 'pinia'
import { fetchDepartments, fetchDoctors, fetchSchedules, searchDepartments, searchDoctors } from '@/api/hospital'
import { cancelAppointment, createAppointment, fetchAppointments } from '@/api/appointment'
import { createPatient, deletePatient, fetchPatients } from '@/api/patient'

export const useHospitalStore = defineStore('hospital', {
  state: () => ({
    departments: [],
    doctors: [],
    schedules: [],
    patients: [],
    appointments: [],
    selectedDepartmentId: null,
    selectedDoctorId: null,
    selectedScheduleId: null,
    loading: false
  }),
  getters: {
    selectedDepartment: (state) => state.departments.find((item) => item.id === state.selectedDepartmentId),
    selectedDoctor: (state) => state.doctors.find((item) => item.id === state.selectedDoctorId),
    selectedSchedule: (state) => state.schedules.find((item) => item.id === state.selectedScheduleId)
  },
  actions: {
    async loadDepartments() {
      this.departments = await fetchDepartments()
      if (!this.selectedDepartmentId && this.departments.length > 0) {
        this.selectedDepartmentId = this.departments[0].id
      }
    },
    async searchDepartments(keyword) {
      this.departments = await searchDepartments(keyword)
      this.selectedDepartmentId = this.departments[0]?.id || null
      this.selectedDoctorId = null
      this.selectedScheduleId = null
      this.doctors = []
      this.schedules = []
      if (this.selectedDepartmentId) {
        await this.selectDepartment(this.selectedDepartmentId)
      }
    },
    async selectDepartment(departmentId) {
      this.selectedDepartmentId = departmentId
      this.selectedDoctorId = null
      this.selectedScheduleId = null
      this.schedules = []
      this.doctors = await fetchDoctors(departmentId)
      if (this.doctors.length > 0) {
        await this.selectDoctor(this.doctors[0].id)
      }
    },
    async selectDoctor(doctorId) {
      this.selectedDoctorId = doctorId
      this.selectedScheduleId = null
      this.schedules = await fetchSchedules(doctorId)
    },
    async searchDoctors(keyword) {
      this.doctors = await searchDoctors(keyword)
      this.selectedDoctorId = this.doctors[0]?.id || null
      this.selectedScheduleId = null
      this.schedules = []
      if (this.selectedDoctorId) {
        await this.selectDoctor(this.selectedDoctorId)
      }
    },
    selectSchedule(scheduleId) {
      this.selectedScheduleId = scheduleId
    },
    async loadPatients(userId) {
      this.patients = await fetchPatients(userId)
    },
    async addPatient(payload) {
      await createPatient(payload)
      await this.loadPatients(payload.userId)
    },
    async removePatient(userId, patientId) {
      await deletePatient(userId, patientId)
      await this.loadPatients(userId)
    },
    async submitAppointment(payload) {
      const appointment = await createAppointment(payload)
      await this.loadAppointments(payload.userId)
      await this.selectDoctor(this.selectedDoctorId)
      return appointment
    },
    async loadAppointments(userId) {
      this.appointments = await fetchAppointments(userId)
    },
    async cancelAppointment(userId, appointmentId) {
      await cancelAppointment(userId, appointmentId)
      await this.loadAppointments(userId)
      if (this.selectedDoctorId) {
        await this.selectDoctor(this.selectedDoctorId)
      }
    }
  }
})
