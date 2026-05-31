<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useTaskStore } from '@/stores/task'
import { useI18n } from '@/i18n'

const taskStore = useTaskStore()
const { t, tStatus } = useI18n()

onMounted(async () => {
  await Promise.all([taskStore.fetchStats(), taskStore.fetchTasks({ parentOnly: true, size: 5 })])
})

const statCards = computed(() => [
  { key: 'todo', label: t('dashboard.todo'), color: '#6b7280' },
  { key: 'inProgress', label: t('dashboard.inProgress'), color: '#3b82f6' },
  { key: 'done', label: t('dashboard.done'), color: '#10b981' },
])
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
    </div>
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
  grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
  gap: 1rem;
  margin-bottom: 1.5rem;
}

.stat-card {
  text-align: center;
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
