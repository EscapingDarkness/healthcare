import { createRouter, createWebHistory } from 'vue-router'
import { useSessionStore } from '@/stores/session'
import AdminAppointmentView from '@/views/admin/AdminAppointmentView.vue'
import AdminDashboardView from '@/views/admin/AdminDashboardView.vue'
import AdminDoctorView from '@/views/admin/AdminDoctorView.vue'
import AdminOperationLogView from '@/views/admin/AdminOperationLogView.vue'
import AdminScheduleView from '@/views/admin/AdminScheduleView.vue'
import LoginView from '@/views/LoginView.vue'
import MyAppointmentsView from '@/views/MyAppointmentsView.vue'
import RegisterView from '@/views/RegisterView.vue'
import RegistrationView from '@/views/RegistrationView.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      name: 'registration',
      component: RegistrationView,
      meta: { requiresAuth: true, patientOnly: true }
    },
    {
      path: '/appointments',
      name: 'appointments',
      component: MyAppointmentsView,
      meta: { requiresAuth: true, patientOnly: true }
    },
    {
      path: '/login',
      name: 'login',
      component: LoginView
    },
    {
      path: '/register',
      name: 'register',
      component: RegisterView
    },
    {
      path: '/admin',
      name: 'admin-dashboard',
      component: AdminDashboardView,
      meta: { requiresAuth: true, requiresAdmin: true }
    },
    {
      path: '/admin/schedules',
      name: 'admin-schedules',
      component: AdminScheduleView,
      meta: { requiresAuth: true, requiresAdmin: true }
    },
    {
      path: '/admin/doctors',
      name: 'admin-doctors',
      component: AdminDoctorView,
      meta: { requiresAuth: true, requiresAdmin: true }
    },
    {
      path: '/admin/appointments',
      name: 'admin-appointments',
      component: AdminAppointmentView,
      meta: { requiresAuth: true, requiresAdmin: true }
    },
    {
      path: '/admin/operation-logs',
      name: 'admin-operation-logs',
      component: AdminOperationLogView,
      meta: { requiresAuth: true, requiresAdmin: true }
    }
  ]
})

router.beforeEach((to) => {
  const session = useSessionStore()
  if (to.meta.requiresAuth && !session.isLoggedIn) {
    return '/login'
  }
  if (to.meta.requiresAdmin && !session.isAdmin) {
    return '/'
  }
  if (to.meta.patientOnly && session.isAdmin) {
    return '/admin'
  }
  if ((to.name === 'login' || to.name === 'register') && session.isLoggedIn) {
    return '/'
  }
  return true
})

export default router
