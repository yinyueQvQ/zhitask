<script setup lang="ts">
import { onMounted } from 'vue'
import { useTaskStore } from '@/stores/task'

const taskStore = useTaskStore()

onMounted(async () => {
  await Promise.all([taskStore.fetchStats(), taskStore.fetchTasks({ parentOnly: true, size: 5 })])
})

const statCards = [
  { key: 'todo', label: '待办', color: '#6b7280' },
  { key: 'inProgress', label: '进行中', color: '#3b82f6' },
  { key: 'done', label: '已完成', color: '#10b981' },
]
</script>

<template>
  <div class="dashboard">
    <header>
      <h2>工作台</h2>
      <p>多智能体协作任务系统 — 让 AI 帮你拆解与复盘</p>
    </header>
    <div class="stats-grid">
      <div v-for="s in statCards" :key="s.key" class="stat-card card">
        <span class="stat-value" :style="{ color: s.color }">{{ taskStore.stats[s.key] ?? 0 }}</span>
        <span class="stat-label">{{ s.label }}</span>
      </div>
    </div>
    <section class="card recent">
      <h3>最近父任务</h3>
      <ul v-if="taskStore.tasks.length">
        <li v-for="t in taskStore.tasks" :key="t.id">
          <strong>{{ t.title }}</strong>
          <span class="badge" :class="'badge-' + t.status.toLowerCase().replace('_', '-')">{{ t.status }}</span>
        </li>
      </ul>
      <p v-else class="empty">暂无任务，前往「任务」页创建或使用 AI 拆解</p>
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
