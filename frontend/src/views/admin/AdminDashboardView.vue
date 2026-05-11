<script setup>
import { computed, onMounted, ref } from 'vue'
import { fetchDailyAppointmentStats, fetchPopularDepartmentStats } from '@/api/admin'
import { useSessionStore } from '@/stores/session'

const session = useSessionStore()
const dailyStats = ref([])
const popularDepartments = ref([])
const errorMessage = ref('')

const dailyChart = computed(() => buildChart(
  dailyStats.value.slice().reverse(),
  (item) => item.visitDate,
  '#f28c3c'
))
const departmentChart = computed(() => buildChart(
  popularDepartments.value,
  (item) => item.departmentName,
  '#2797ad'
))

const chartWidth = 620
const chartHeight = 300
const chartPadding = {
  top: 24,
  right: 22,
  bottom: 58,
  left: 46
}

function buildChart(items, labelGetter, color) {
  const values = items.map((item) => Number(item.appointmentCount || 0))
  const maxValue = Math.max(1, ...values)
  const yMax = Math.max(5, Math.ceil(maxValue / 5) * 5)
  const plotWidth = chartWidth - chartPadding.left - chartPadding.right
  const plotHeight = chartHeight - chartPadding.top - chartPadding.bottom
  const slotWidth = items.length > 0 ? plotWidth / items.length : plotWidth
  const barWidth = Math.min(42, slotWidth * 0.56)
  const ticks = Array.from({ length: 6 }, (_, index) => Math.round((yMax / 5) * index)).reverse()

  return {
    color,
    yMax,
    ticks,
    items: items.map((item, index) => {
      const count = Number(item.appointmentCount || 0)
      const height = (count / yMax) * plotHeight
      const x = chartPadding.left + slotWidth * index + (slotWidth - barWidth) / 2
      const y = chartPadding.top + plotHeight - height
      return {
        key: `${labelGetter(item)}-${index}`,
        label: labelGetter(item),
        count,
        x,
        y,
        width: barWidth,
        height
      }
    })
  }
}

async function loadStats() {
  errorMessage.value = ''
  try {
    const [daily, popular] = await Promise.all([
      fetchDailyAppointmentStats(session.userId),
      fetchPopularDepartmentStats(session.userId)
    ])
    dailyStats.value = daily
    popularDepartments.value = popular
  } catch (error) {
    errorMessage.value = error.message
  }
}

onMounted(loadStats)
</script>

<template>
  <section class="page-header">
    <div>
      <p class="eyebrow">管理后台</p>
      <h1>数据统计面板</h1>
    </div>
  </section>

  <p v-if="errorMessage" class="message error">{{ errorMessage }}</p>

  <section class="admin-grid">
    <section class="panel">
      <div class="panel-title">
        <h2>每日预约量</h2>
      </div>
      <div class="axis-chart">
        <svg v-if="dailyStats.length > 0" :viewBox="`0 0 ${chartWidth} ${chartHeight}`" role="img">
          <g class="grid-lines">
            <line
              v-for="tick in dailyChart.ticks"
              :key="tick"
              :x1="chartPadding.left"
              :x2="chartWidth - chartPadding.right"
              :y1="chartPadding.top + ((dailyChart.yMax - tick) / dailyChart.yMax) * (chartHeight - chartPadding.top - chartPadding.bottom)"
              :y2="chartPadding.top + ((dailyChart.yMax - tick) / dailyChart.yMax) * (chartHeight - chartPadding.top - chartPadding.bottom)"
            />
          </g>
          <line class="axis-line" :x1="chartPadding.left" :x2="chartPadding.left" :y1="chartPadding.top" :y2="chartHeight - chartPadding.bottom" />
          <line class="axis-line" :x1="chartPadding.left" :x2="chartWidth - chartPadding.right" :y1="chartHeight - chartPadding.bottom" :y2="chartHeight - chartPadding.bottom" />
          <g class="axis-labels">
            <text
              v-for="tick in dailyChart.ticks"
              :key="tick"
              :x="chartPadding.left - 10"
              :y="chartPadding.top + ((dailyChart.yMax - tick) / dailyChart.yMax) * (chartHeight - chartPadding.top - chartPadding.bottom) + 4"
              text-anchor="end"
            >
              {{ tick }}
            </text>
          </g>
          <g>
            <g v-for="item in dailyChart.items" :key="item.key">
              <rect class="axis-bar" :x="item.x" :y="item.y" :width="item.width" :height="item.height" :fill="dailyChart.color" />
              <text class="bar-value" :x="item.x + item.width / 2" :y="item.y - 6" text-anchor="middle">{{ item.count }}</text>
              <text class="x-label" :x="item.x + item.width / 2" :y="chartHeight - 30" text-anchor="middle">{{ item.label.slice(5) }}</text>
            </g>
          </g>
        </svg>
        <p v-if="dailyStats.length === 0">暂无预约数据</p>
      </div>
    </section>

    <section class="panel">
      <div class="panel-title">
        <h2>热门科室</h2>
      </div>
      <div class="axis-chart">
        <svg v-if="popularDepartments.length > 0" :viewBox="`0 0 ${chartWidth} ${chartHeight}`" role="img">
          <g class="grid-lines">
            <line
              v-for="tick in departmentChart.ticks"
              :key="tick"
              :x1="chartPadding.left"
              :x2="chartWidth - chartPadding.right"
              :y1="chartPadding.top + ((departmentChart.yMax - tick) / departmentChart.yMax) * (chartHeight - chartPadding.top - chartPadding.bottom)"
              :y2="chartPadding.top + ((departmentChart.yMax - tick) / departmentChart.yMax) * (chartHeight - chartPadding.top - chartPadding.bottom)"
            />
          </g>
          <line class="axis-line" :x1="chartPadding.left" :x2="chartPadding.left" :y1="chartPadding.top" :y2="chartHeight - chartPadding.bottom" />
          <line class="axis-line" :x1="chartPadding.left" :x2="chartWidth - chartPadding.right" :y1="chartHeight - chartPadding.bottom" :y2="chartHeight - chartPadding.bottom" />
          <g class="axis-labels">
            <text
              v-for="tick in departmentChart.ticks"
              :key="tick"
              :x="chartPadding.left - 10"
              :y="chartPadding.top + ((departmentChart.yMax - tick) / departmentChart.yMax) * (chartHeight - chartPadding.top - chartPadding.bottom) + 4"
              text-anchor="end"
            >
              {{ tick }}
            </text>
          </g>
          <g>
            <g v-for="item in departmentChart.items" :key="item.key">
              <rect class="axis-bar" :x="item.x" :y="item.y" :width="item.width" :height="item.height" :fill="departmentChart.color" />
              <text class="bar-value" :x="item.x + item.width / 2" :y="item.y - 6" text-anchor="middle">{{ item.count }}</text>
              <text class="x-label" :x="item.x + item.width / 2" :y="chartHeight - 30" text-anchor="middle">{{ item.label }}</text>
            </g>
          </g>
        </svg>
        <p v-if="popularDepartments.length === 0">暂无科室数据</p>
      </div>
    </section>
  </section>
</template>
