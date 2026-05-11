import http from './http'

export function fetchDepartments() {
  return http.get('/hospital/departments')
}

export function searchDepartments(keyword) {
  return http.get('/hospital/departments/search', { params: { keyword } })
}

export function fetchDoctors(departmentId) {
  return http.get(`/hospital/departments/${departmentId}/doctors`)
}

export function searchDoctors(keyword) {
  return http.get('/hospital/doctors/search', { params: { keyword } })
}

export function fetchSchedules(doctorId) {
  return http.get(`/hospital/doctors/${doctorId}/schedules`)
}
