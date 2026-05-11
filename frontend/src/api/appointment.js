import http from './http'

export function createAppointment(payload) {
  return http.post('/appointments', payload)
}

export function fetchAppointments(userId) {
  return http.get('/appointments', { params: { userId } })
}

export function cancelAppointment(userId, appointmentId) {
  return http.put(`/appointments/${appointmentId}/cancel`, null, { params: { userId } })
}
