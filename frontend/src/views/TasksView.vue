<script setup lang="ts">
import { ref, onMounted, watch, computed } from 'vue'
import { useTaskStore, type Task } from '@/stores/task'
import { useToastStore } from '@/stores/toast'
import { useI18n } from '@/i18n'
import { marked } from 'marked'
import DOMPurify from 'dompurify'
import { isDueSoonDueDate, isOverdueDueDate, normalizeDueDate } from '@/utils/date'

const taskStore = useTaskStore()
const toast = useToastStore()
const { t, tPriority, locale } = useI18n()
const keyword = ref('')
const statusFilter = ref('')
const categoryFilter = ref<number | undefined>()
const decomposeText = ref('')
const decomposeLoading = ref(false)
const priorityTip = ref('')
const parentSummary = ref('')
const summaryLoading = ref(false)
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

/** 父任务列表 | 某父任务的子任务详情 */
const viewMode = ref<'parents' | 'subtasks'>('parents')
const activeParent = ref<Task | null>(null)
const subtasks = ref<Task[]>([])
const detailLoading = ref(false)

const displayTasks = computed(() =>
  viewMode.value === 'parents' ? taskStore.tasks : subtasks.value
)

const statusTabs = computed(() => [
  { value: '', label: t('tasks.filterAll') },
  { value: 'TODO', label: t('tasks.filterTodo') },
  { value: 'IN_PROGRESS', label: t('tasks.filterInProgress') },
  { value: 'DONE', label: t('tasks.filterDone') },
])

function resetDecomposeDefault() {
  decomposeText.value = t('tasks.decomposeDefault')
}

onMounted(async () => {
  resetDecomposeDefault()
  await taskStore.fetchCategories()
  await loadParents()
})

watch(locale, resetDecomposeDefault)

async function loadParents() {
  viewMode.value = 'parents'
  activeParent.value = null
  subtasks.value = []
  parentSummary.value = ''
  await taskStore.fetchTasks({
    parentOnly: true,
    size: 50,
    status: statusFilter.value || undefined,
    categoryId: categoryFilter.value,
  })
}

async function setCategoryFilter(id: number | undefined) {
  categoryFilter.value = id
  if (viewMode.value === 'parents') await loadParents()
}

function isOverdue(task: Task) {
  return isOverdueDueDate(task.dueDate, task.status)
}

function isDueSoon(task: Task) {
  return isDueSoonDueDate(task.dueDate, task.status)
}

function formatDueDate(task: Task) {
  return normalizeDueDate(task.dueDate) ?? ''
}

function renderMd(text: string) {
  return DOMPurify.sanitize(marked.parse(text, { async: false }) as string)
}

async function completeAllSubtasks() {
  if (!activeParent.value) return
  try {
    const count = await taskStore.completeAllSubtasks(activeParent.value.id)
    toast.success(t('tasks.completeAllSuccess', { count }))
    const detail = await taskStore.fetchTaskDetail(activeParent.value.id)
    activeParent.value = detail
    subtasks.value = detail.subtasks ?? []
    await taskStore.fetchStats()
  } catch (e: unknown) {
    toast.error(e instanceof Error ? e.message : '失败')
  }
}

async function summarizeParent() {
  if (!activeParent.value) return
  summaryLoading.value = true
  try {
    parentSummary.value = await taskStore.summarizeParent(activeParent.value.id)
    toast.success(t('tasks.aiSummarize'))
  } catch (e: unknown) {
    toast.error(e instanceof Error ? e.message : '失败')
  } finally {
    summaryLoading.value = false
  }
}

async function setStatusFilter(status: string) {
  statusFilter.value = status
  if (viewMode.value === 'parents') {
    await loadParents()
  }
}

async function openSubtasks(task: Task) {
  if (!task.subtaskCount && !task.aiSuggested) return
  detailLoading.value = true
  priorityTip.value = ''
  try {
    const detail = await taskStore.fetchTaskDetail(task.id)
    activeParent.value = detail
    subtasks.value = detail.subtasks ?? []
    viewMode.value = 'subtasks'
  } finally {
    detailLoading.value = false
  }
}

async function search() {
  if (viewMode.value === 'subtasks') return
  await taskStore.fetchTasks({
    keyword: keyword.value || undefined,
    parentOnly: true,
    status: statusFilter.value || undefined,
  })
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
  form.value = {
    title: '',
    description: '',
    priority: 'MEDIUM',
    status: 'TODO',
    categoryId: undefined,
    attachmentFileId: undefined,
  }
  pendingFile.value = null
  uploadHint.value = ''
  await loadParents()
}

async function refreshSubtasksIfNeeded() {
  if (viewMode.value === 'subtasks' && activeParent.value) {
    const detail = await taskStore.fetchTaskDetail(activeParent.value.id)
    activeParent.value = detail
    subtasks.value = detail.subtasks ?? []
  } else if (viewMode.value === 'parents') {
    await loadParents()
  }
}

async function patchTask(task: Task, patch: { status?: string; categoryId?: number | null }) {
  try {
    await taskStore.updateTask(task.id, {
      title: task.title,
      description: task.description ?? '',
      priority: task.priority,
      status: patch.status ?? task.status,
      categoryId: patch.categoryId !== undefined ? patch.categoryId ?? undefined : task.categoryId,
    })
    await refreshSubtasksIfNeeded()
    toast.success(t('common.save'))
  } catch (e: unknown) {
    toast.error(e instanceof Error ? e.message : '保存失败')
  }
}

async function changeStatus(task: Task, status: string) {
  if (status === task.status) return
  await patchTask(task, { status })
}

async function changeCategory(task: Task, raw: string) {
  const categoryId = raw ? Number(raw) : null
  const current = task.categoryId ?? null
  if (categoryId === current) return
  await patchTask(task, { categoryId })
}

async function downloadAttachment(fileId: string) {
  await taskStore.downloadFile(fileId)
}

async function decompose() {
  decomposeLoading.value = true
  try {
    const created = await taskStore.aiDecompose(decomposeText.value, categoryFilter.value)
    toast.success(t('tasks.decomposeSuccess'))
    await loadParents()
    const parent = created[0]
    if (parent) await openSubtasks(parent)
  } catch (e: unknown) {
    toast.error(e instanceof Error ? e.message : '拆解失败')
  } finally {
    decomposeLoading.value = false
  }
}

async function suggestPriority(id: number) {
  priorityTip.value = await taskStore.aiPriority(id)
}

async function toggleDone(task: Task) {
  const status = task.status === 'DONE' ? 'TODO' : 'DONE'
  await patchTask(task, { status })
}

async function deleteTask(task: Task) {
  try {
    await taskStore.deleteTask(task.id)
    toast.success(t('common.delete'))
  } catch (e: unknown) {
    toast.error(e instanceof Error ? e.message : '删除失败')
    return
  }
  if (viewMode.value === 'subtasks' && activeParent.value?.id === task.id) {
    await loadParents()
  } else if (viewMode.value === 'subtasks' && activeParent.value) {
    const detail = await taskStore.fetchTaskDetail(activeParent.value.id)
    if (!detail.subtasks?.length) {
      await loadParents()
    } else {
      activeParent.value = detail
      subtasks.value = detail.subtasks
    }
  }
}

function onTaskDblClick(task: Task) {
  if (viewMode.value === 'parents' && (task.subtaskCount || task.aiSuggested)) {
    openSubtasks(task)
  }
}
</script>

<template>
  <div class="tasks-page">
    <header class="page-header">
      <h2>{{ t('tasks.title') }}</h2>
      <div class="actions">
        <input
          v-model="keyword"
          :placeholder="t('tasks.searchPlaceholder')"
          :disabled="viewMode === 'subtasks'"
          @keyup.enter="search"
        />
        <button class="btn btn-ghost" :disabled="viewMode === 'subtasks'" @click="search">
          {{ t('common.search') }}
        </button>
        <button class="btn btn-primary" @click="showForm = !showForm">{{ t('tasks.create') }}</button>
      </div>
    </header>

    <div v-if="viewMode === 'parents'" class="status-tabs">
      <button
        v-for="tab in statusTabs"
        :key="tab.value"
        class="btn btn-ghost sm tab-btn"
        :class="{ active: statusFilter === tab.value }"
        type="button"
        @click="setStatusFilter(tab.value)"
      >
        {{ tab.label }}
      </button>
      <select v-model="categoryFilter" class="category-select" @change="setCategoryFilter(categoryFilter)">
        <option :value="undefined">{{ t('tasks.allCategories') }}</option>
        <option v-for="c in taskStore.categories" :key="c.id" :value="c.id">{{ c.name }}</option>
      </select>
    </div>

    <section v-if="viewMode === 'parents'" class="card ai-box">
      <h3>{{ t('tasks.aiDecompose') }}</h3>
      <textarea v-model="decomposeText" rows="3" :placeholder="t('tasks.decomposePlaceholder')" />
      <button class="btn btn-primary" :disabled="decomposeLoading" @click="decompose">
        {{ decomposeLoading ? t('tasks.decomposing') : t('tasks.decomposeBtn') }}
      </button>
    </section>

    <nav v-if="viewMode === 'subtasks' && activeParent" class="breadcrumb card">
      <button class="btn btn-ghost sm" type="button" @click="loadParents">
        ← {{ t('tasks.backToParents') }}
      </button>
      <div class="breadcrumb-body">
        <h3>{{ t('tasks.subtasksTitle') }}</h3>
        <p class="parent-title">{{ activeParent.title }}</p>
        <p v-if="activeParent.description" class="parent-desc">{{ activeParent.description }}</p>
        <span class="sort-hint">{{ t('tasks.sortedByPriority') }}</span>
        <div class="subtask-actions">
          <button class="btn btn-primary sm" :disabled="summaryLoading" @click="summarizeParent">
            {{ summaryLoading ? t('common.processing') : t('tasks.aiSummarize') }}
          </button>
          <button class="btn btn-ghost sm" @click="completeAllSubtasks">{{ t('tasks.completeAll') }}</button>
        </div>
      </div>
    </nav>

    <div v-if="parentSummary" class="card summary-box md-body" v-html="renderMd(parentSummary)" />

    <form v-if="showForm && viewMode === 'parents'" class="card form" @submit.prevent="submitForm">
      <input v-model="form.title" :placeholder="t('tasks.titlePlaceholder')" required />
      <textarea v-model="form.description" :placeholder="t('tasks.descPlaceholder')" rows="2" />
      <select v-model="form.priority">
        <option value="LOW">{{ t('priority.LOW') }}</option>
        <option value="MEDIUM">{{ t('priority.MEDIUM') }}</option>
        <option value="HIGH">{{ t('priority.HIGH') }}</option>
        <option value="URGENT">{{ t('priority.URGENT') }}</option>
      </select>
      <select v-model="form.status">
        <option value="TODO">{{ t('status.TODO') }}</option>
        <option value="IN_PROGRESS">{{ t('status.IN_PROGRESS') }}</option>
        <option value="DONE">{{ t('status.DONE') }}</option>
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

    <div v-if="taskStore.loading || detailLoading" class="loading">{{ t('common.loading') }}</div>
    <div v-else-if="!displayTasks.length" class="loading">
      {{ viewMode === 'subtasks' ? t('tasks.noSubtasks') : t('dashboard.empty') }}
    </div>
    <div v-else class="task-list">
      <article
        v-for="task in displayTasks"
        :key="task.id"
        class="task-item card"
        :class="{
          clickable: viewMode === 'parents' && (task.subtaskCount || task.aiSuggested),
          overdue: isOverdue(task),
          'due-soon': isDueSoon(task),
        }"
        @dblclick="onTaskDblClick(task)"
      >
        <div class="task-head">
          <label @dblclick.stop>
            <input type="checkbox" :checked="task.status === 'DONE'" @change="toggleDone(task)" />
            <strong>{{ task.title }}</strong>
          </label>
          <span class="badge" :class="'badge-' + task.priority.toLowerCase()">{{ tPriority(task.priority) }}</span>
        </div>
        <p v-if="task.description" class="desc">{{ task.description }}</p>
        <div class="task-foot">
          <label class="inline-field" @click.stop>
            <span>{{ t('tasks.statusLabel') }}</span>
            <select class="inline-select" :value="task.status" @change="changeStatus(task, ($event.target as HTMLSelectElement).value)">
              <option value="TODO">{{ t('status.TODO') }}</option>
              <option value="IN_PROGRESS">{{ t('status.IN_PROGRESS') }}</option>
              <option value="DONE">{{ t('status.DONE') }}</option>
            </select>
          </label>
          <label class="inline-field" @click.stop>
            <span>{{ t('tasks.categoryLabel') }}</span>
            <select
              class="inline-select"
              :value="task.categoryId ?? ''"
              @change="changeCategory(task, ($event.target as HTMLSelectElement).value)"
            >
              <option value="">{{ t('tasks.noCategory') }}</option>
              <option v-for="c in taskStore.categories" :key="c.id" :value="c.id">{{ c.name }}</option>
            </select>
          </label>
          <span v-if="viewMode === 'parents' && task.subtaskCount" class="subtask-badge">
            {{ t('tasks.subtaskCount', { count: task.subtaskCount }) }}
          </span>
          <span v-if="viewMode === 'parents' && (task.subtaskCount || task.aiSuggested)" class="hint-text">
            {{ t('tasks.doubleClickHint') }}
          </span>
          <span v-if="formatDueDate(task)">{{ t('tasks.dueDate', { date: formatDueDate(task) }) }}</span>
          <span v-if="isOverdue(task)" class="warn-tag">{{ t('tasks.overdueTag') }}</span>
          <span v-else-if="isDueSoon(task)" class="soon-tag">{{ t('tasks.dueSoonTag') }}</span>
          <span v-if="task.aiSuggested" class="ai-tag">AI</span>
          <button
            v-if="task.attachmentFileId"
            class="btn btn-ghost sm"
            @click.stop="downloadAttachment(task.attachmentFileId!)"
          >
            {{ t('tasks.downloadAttachment') }}
          </button>
          <button class="btn btn-ghost sm" @click.stop="suggestPriority(task.id)">
            {{ t('tasks.prioritySuggest') }}
          </button>
          <button class="btn btn-ghost sm" @click.stop="deleteTask(task)">{{ t('common.delete') }}</button>
        </div>
      </article>
    </div>
  </div>
</template>

<style scoped>
.category-select {
  margin-left: auto;
  min-width: 120px;
}

.subtask-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  margin-top: 0.5rem;
}

.summary-box {
  margin-bottom: 1rem;
  font-size: 0.9rem;
}

.task-item.overdue {
  border-color: var(--danger);
}

.task-item.due-soon {
  border-color: var(--warning);
}

.warn-tag {
  color: #fca5a5;
  font-weight: 600;
}

.soon-tag {
  color: #fcd34d;
  font-weight: 600;
}

.status-tabs {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  margin-bottom: 1rem;
}

.tab-btn.active {
  background: var(--primary);
  color: #fff;
}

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

.breadcrumb {
  margin-bottom: 1rem;
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.breadcrumb-body h3 {
  margin-bottom: 0.25rem;
}

.parent-title {
  font-weight: 600;
  font-size: 1rem;
}

.parent-desc {
  color: var(--muted);
  font-size: 0.9rem;
  margin: 0.25rem 0;
}

.sort-hint {
  font-size: 0.8rem;
  color: var(--primary);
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

.task-item.clickable {
  cursor: pointer;
}

.task-item.clickable:hover {
  border-color: var(--primary);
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
  white-space: pre-wrap;
}

.task-foot {
  display: flex;
  flex-wrap: wrap;
  gap: 0.5rem;
  align-items: center;
  font-size: 0.8rem;
  color: var(--muted);
}

.inline-field {
  display: inline-flex;
  align-items: center;
  gap: 0.25rem;
}

.inline-select {
  padding: 0.15rem 0.35rem;
  font-size: 0.75rem;
  border-radius: 4px;
  border: 1px solid var(--border);
  background: var(--surface);
  color: inherit;
}

.subtask-badge {
  background: #1e3a5f;
  color: #93c5fd;
  padding: 0.1rem 0.5rem;
  border-radius: 4px;
}

.hint-text {
  color: var(--primary);
  font-size: 0.75rem;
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
  white-space: pre-wrap;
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
