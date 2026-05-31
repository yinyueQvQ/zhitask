<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import { useTaskStore } from '@/stores/task'
import { useI18n } from '@/i18n'

const taskStore = useTaskStore()
const { t, tPriority, locale } = useI18n()
const keyword = ref('')
const decomposeText = ref('')
const decomposeLoading = ref(false)
const priorityTip = ref('')
const showForm = ref(false)
const form = ref({
  title: '',
  description: '',
  priority: 'MEDIUM',
  status: 'TODO',
  categoryId: undefined as number | undefined,
  attachmentFileId: undefined as string | undefined,
})
const pendingFile = ref<File | null>(null)
const uploadHint = ref('')

function resetDecomposeDefault() {
  decomposeText.value = t('tasks.decomposeDefault')
}

onMounted(async () => {
  resetDecomposeDefault()
  await taskStore.fetchCategories()
  await taskStore.fetchTasks({ parentOnly: true })
})

watch(locale, resetDecomposeDefault)

async function search() {
  await taskStore.fetchTasks({ keyword: keyword.value || undefined, parentOnly: true })
}

async function onFileSelected(e: Event) {
  const input = e.target as HTMLInputElement
  const file = input.files?.[0]
  if (!file) return
  pendingFile.value = file
  uploadHint.value = t('tasks.uploading')
  try {
    const uploaded = await taskStore.uploadFile(file)
    form.value.attachmentFileId = uploaded.fileId
    uploadHint.value = t('tasks.uploaded', { name: uploaded.originalFilename })
  } catch {
    uploadHint.value = t('tasks.uploadFailed')
    pendingFile.value = null
  }
}

async function submitForm() {
  await taskStore.createTask(form.value)
  showForm.value = false
  form.value = { title: '', description: '', priority: 'MEDIUM', status: 'TODO' }
  pendingFile.value = null
  uploadHint.value = ''
}

async function downloadAttachment(fileId: string) {
  await taskStore.downloadFile(fileId)
}

async function decompose() {
  decomposeLoading.value = true
  try {
    await taskStore.aiDecompose(decomposeText.value)
    await taskStore.fetchTasks({ parentOnly: true })
  } finally {
    decomposeLoading.value = false
  }
}

async function suggestPriority(id: number) {
  priorityTip.value = await taskStore.aiPriority(id)
}

async function toggleDone(task: { id: number; status: string }) {
  const status = task.status === 'DONE' ? 'TODO' : 'DONE'
  await taskStore.updateTask(task.id, { status } as never)
}
</script>

<template>
  <div class="tasks-page">
    <header class="page-header">
      <h2>{{ t('tasks.title') }}</h2>
      <div class="actions">
        <input v-model="keyword" :placeholder="t('tasks.searchPlaceholder')" @keyup.enter="search" />
        <button class="btn btn-ghost" @click="search">{{ t('common.search') }}</button>
        <button class="btn btn-primary" @click="showForm = !showForm">{{ t('tasks.create') }}</button>
      </div>
    </header>

    <section class="card ai-box">
      <h3>{{ t('tasks.aiDecompose') }}</h3>
      <textarea v-model="decomposeText" rows="3" :placeholder="t('tasks.decomposePlaceholder')" />
      <button class="btn btn-primary" :disabled="decomposeLoading" @click="decompose">
        {{ decomposeLoading ? t('tasks.decomposing') : t('tasks.decomposeBtn') }}
      </button>
    </section>

    <form v-if="showForm" class="card form" @submit.prevent="submitForm">
      <input v-model="form.title" :placeholder="t('tasks.titlePlaceholder')" required />
      <textarea v-model="form.description" :placeholder="t('tasks.descPlaceholder')" rows="2" />
      <select v-model="form.priority">
        <option value="LOW">{{ t('priority.LOW') }}</option>
        <option value="MEDIUM">{{ t('priority.MEDIUM') }}</option>
        <option value="HIGH">{{ t('priority.HIGH') }}</option>
        <option value="URGENT">{{ t('priority.URGENT') }}</option>
      </select>
      <select v-model="form.categoryId">
        <option :value="undefined">{{ t('tasks.noCategory') }}</option>
        <option v-for="c in taskStore.categories" :key="c.id" :value="c.id">{{ c.name }}</option>
      </select>
      <label class="file-label">
        {{ t('tasks.attachment') }}
        <input type="file" accept=".txt,.jpg,.jpeg,.png,.gif,.pdf,.doc,.docx,.md" @change="onFileSelected" />
      </label>
      <p v-if="uploadHint" class="upload-hint">{{ uploadHint }}</p>
      <button class="btn btn-primary" type="submit">{{ t('common.save') }}</button>
    </form>

    <p v-if="priorityTip" class="priority-tip card">{{ priorityTip }}</p>

    <div v-if="taskStore.loading" class="loading">{{ t('common.loading') }}</div>
    <div v-else class="task-list">
      <article v-for="task in taskStore.tasks" :key="task.id" class="task-item card">
        <div class="task-head">
          <label>
            <input type="checkbox" :checked="task.status === 'DONE'" @change="toggleDone(task)" />
            <strong>{{ task.title }}</strong>
          </label>
          <span class="badge" :class="'badge-' + task.priority.toLowerCase()">{{ tPriority(task.priority) }}</span>
        </div>
        <p v-if="task.description" class="desc">{{ task.description }}</p>
        <div class="task-foot">
          <span v-if="task.categoryName">{{ task.categoryName }}</span>
          <span v-if="task.dueDate">{{ t('tasks.dueDate', { date: task.dueDate }) }}</span>
          <span v-if="task.aiSuggested" class="ai-tag">AI</span>
          <button
            v-if="task.attachmentFileId"
            class="btn btn-ghost sm"
            @click="downloadAttachment(task.attachmentFileId!)"
          >
            {{ t('tasks.downloadAttachment') }}
          </button>
          <button class="btn btn-ghost sm" @click="suggestPriority(task.id)">{{ t('tasks.prioritySuggest') }}</button>
          <button class="btn btn-ghost sm" @click="taskStore.deleteTask(task.id)">{{ t('common.delete') }}</button>
        </div>
      </article>
    </div>
  </div>
</template>

<style scoped>
.page-header {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-between;
  align-items: center;
  gap: 1rem;
  margin-bottom: 1rem;
}

.actions {
  display: flex;
  gap: 0.5rem;
}

.ai-box {
  margin-bottom: 1rem;
}

.ai-box h3 {
  margin-bottom: 0.5rem;
}

.ai-box textarea {
  width: 100%;
  margin-bottom: 0.5rem;
}

.form {
  display: grid;
  gap: 0.5rem;
  margin-bottom: 1rem;
}

.task-list {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.task-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.desc {
  color: var(--muted);
  font-size: 0.9rem;
  margin: 0.35rem 0;
}

.task-foot {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  align-items: center;
  font-size: 0.8rem;
  color: var(--muted);
}

.ai-tag {
  background: #312e81;
  color: #a5b4fc;
  padding: 0.1rem 0.4rem;
  border-radius: 4px;
}

.sm {
  padding: 0.25rem 0.5rem;
  font-size: 0.75rem;
}

.priority-tip {
  margin-bottom: 1rem;
  font-size: 0.9rem;
}

.loading {
  color: var(--muted);
}

.file-label {
  display: flex;
  flex-direction: column;
  gap: 0.25rem;
  font-size: 0.85rem;
  color: var(--muted);
}

.upload-hint {
  font-size: 0.8rem;
  color: var(--muted);
  margin: 0;
}
</style>
