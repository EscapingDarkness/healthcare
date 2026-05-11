import http from './http'

function withAdmin(params, adminUserId) {
  return { ...(params || {}), adminUserId }
}

export function fetchAdminSchedules(adminUserId, params) {
  return http.get('/admin/schedules', { params: withAdmin(params, adminUserId) })
}

export function createAdminSchedule(adminUserId, payload) {
  return http.post('/admin/schedules', payload, { params: { adminUserId } })
}

export function updateAdminSchedule(adminUserId, scheduleId, payload) {
  return http.put(`/admin/schedules/${scheduleId}`, payload, { params: { adminUserId } })
}

export function fetchAdminAppointments(adminUserId) {
  return http.get('/admin/appointments', { params: { adminUserId } })
}

export function sendAppointmentNotification(adminUserId, appointmentId) {
  return http.post(`/admin/appointments/${appointmentId}/send-notification`, null, { params: { adminUserId } })
}

export function checkInAppointment(adminUserId, appointmentId) {
  return http.put(`/admin/appointments/${appointmentId}/check-in`, null, { params: { adminUserId } })
}

export function completeAppointment(adminUserId, appointmentId) {
  return http.put(`/admin/appointments/${appointmentId}/complete`, null, { params: { adminUserId } })
}

export function fetchDailyAppointmentStats(adminUserId) {
  return http.get('/admin/statistics/daily-appointments', { params: { adminUserId } })
}

export function fetchPopularDepartmentStats(adminUserId) {
  return http.get('/admin/statistics/popular-departments', { params: { adminUserId } })
}

export function fetchOperationLogs(adminUserId, params) {
  return http.get('/admin/operation-logs', { params: withAdmin(params, adminUserId) })
}

export function fetchAdminDoctors(adminUserId, params) {
  return http.get('/admin/doctors', { params: withAdmin(params, adminUserId) })
}

export function createAdminDoctor(adminUserId, payload) {
  return http.post('/admin/doctors', payload, { params: { adminUserId } })
}

export function updateAdminDoctor(adminUserId, doctorId, payload) {
  return http.put(`/admin/doctors/${doctorId}`, payload, { params: { adminUserId } })
}

export function deleteAdminDoctor(adminUserId, doctorId) {
  return http.delete(`/admin/doctors/${doctorId}`, { params: { adminUserId } })
}
