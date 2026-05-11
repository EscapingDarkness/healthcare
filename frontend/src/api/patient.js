import http from './http'

export function fetchPatients(userId) {
  return http.get('/patients', { params: { userId } })
}

export function createPatient(payload) {
  return http.post('/patients', payload)
}

export function deletePatient(userId, patientId) {
  return http.delete(`/patients/${patientId}`, { params: { userId } })
}
