<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { marked } from 'marked'
import DOMPurify from 'dompurify'
import { useTaskStore } from '@/stores/task'
import { useChatStore } from '@/stores/chat'
import { useI18n } from '@/i18n'

const taskStore = useTaskStore()
const chatStore = useChatStore()
const { t, tStatus } = useI18n()
const showReport = ref(false)

onMounted(async () => {
  await Promise.all([taskStore.fetchStats(), taskStore.fetchTasks({ parentOnly: true, size: 5 })])
})

const statCards = computed(() => [
  { key: 'todo', label: t('dashboard.todo'), color: '#6b7280' },
  { key: 'inProgress', label: t('dashboard.inProgress'), color: '#3b82f6' },
  { key: 'done', label: t('dashboard.done'), color: '#10b981' },
])

const totalTasks = computed(() => {
  const s = taskStore.stats
  return (s.todo ?? 0) + (s.inProgress ?? 0) + (s.done ?? 0)
})

const completionRate = computed(() => {
  const total = totalTasks.value
  if (total === 0) return 0
  return Math.round(((taskStore.stats.done ?? 0) / total) * 100)
})

function renderMd(text: string) {
  return DOMPurify.sanitize(marked.parse(text, { async: false }) as string)
}

async function generateReport() {
  await chatStore.fetchWeeklyReport()
  showReport.value = true
}
</script>

<template>
  <div class="dashboard">
    <header>
      <h2>{{ t('dashboard.title') }}</h2>
      <p>{{ t('dashboard.subtitle') }}</p>
    </header>

    <div class="stats-grid">
      <div v-for="s in statCards" :key="s.key" class="stat-card card">
        <span class="stat-value" :style="{ color: s.color }">{{ taskStore.stats[s.key] ?? 0 }}</span>
        <span class="stat-label">{{ s.label }}</span>
      </div>
      <div class="stat-card card highlight">
        <span class="stat-value" style="color: #8b5cf6">{{ completionRate }}%</span>
        <span class="stat-label">{{ t('dashboard.completionRate') }}</span>
      </div>
    </div>

    <section class="card ai-report-box">
      <div class="report-head">
        <div>
          <h3>{{ t('dashboard.weeklyReport') }}</h3>
          <p>{{ t('dashboard.weeklyReportDesc') }}</p>
        </div>
        <button class="btn btn-primary" :disabled="chatStore.reportLoading" @click="generateReport">
          {{ chatStore.reportLoading ? t('dashboard.generating') : t('dashboard.generateReport') }}
        </button>
      </div>
      <div v-if="showReport && chatStore.weeklyReport" class="report-body md-body" v-html="renderMd(chatStore.weeklyReport)" />
    </section>

    <section class="card recent">
      <h3>{{ t('dashboard.recentTasks') }}</h3>
      <ul v-if="taskStore.tasks.length">
        <li v-for="task in taskStore.tasks" :key="task.id">
          <strong>{{ task.title }}</strong>
          <span class="badge" :class="'badge-' + task.status.toLowerCase().replace('_', '-')">
            {{ tStatus(task.status) }}
          </span>
        </li>
      </ul>
      <p v-else class="empty">{{ t('dashboard.empty') }}</p>
    </section>
  </div>
</template>

<style scoped>
header h2 {
  font-size: 1.5rem;
}

header p {
  color: var(--muted);
  margin: 0.25rem 0 1.5rem;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.stat-card {
  text-align: center;
}

.stat-card.highlight {
  border-color: #8b5cf6;
}

.stat-value {
  display: block;
  font-size: 2rem;
  font-weight: 700;
}

.stat-label {
  color: var(--muted);
  font-size: 0.9rem;
}

.ai-report-box {
  margin-bottom: 1.5rem;
}

.report-head {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  align-items: flex-start;
  gap: 1rem;
  margin-bottom: 0.75rem;
}

.report-head h3 {
  margin-bottom: 0.25rem;
}

.report-head p {
  color: var(--muted);
  font-size: 0.85rem;
}

.report-body {
  padding-top: 0.75rem;
  border-top: 1px solid var(--border);
  font-size: 0.9rem;
}

.md-body :deep(h2) {
  font-size: 1rem;
  margin: 0.75rem 0 0.35rem;
}

.md-body :deep(ul) {
  padding-left: 1.2rem;
  margin: 0.35rem 0;
}

.recent h3 {
  margin-bottom: 0.75rem;
}

.recent ul {
  list-style: none;
}

.recent li {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0.5rem 0;
  border-bottom: 1px solid var(--border);
}

.empty {
  color: var(--muted);
}
</style>
