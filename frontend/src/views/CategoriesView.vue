<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useTaskStore } from '@/stores/task'
import { useToastStore } from '@/stores/toast'
import { useI18n } from '@/i18n'

const taskStore = useTaskStore()
const toast = useToastStore()
const { t } = useI18n()

const form = ref({ name: '', color: '#3b82f6' })
const editingId = ref<number | null>(null)

onMounted(() => taskStore.fetchCategories())

async function submit() {
  if (!form.value.name.trim()) return
  try {
    if (editingId.value) {
      await taskStore.updateCategory(editingId.value, form.value)
      toast.success(t('categories.updated'))
    } else {
      await taskStore.createCategory(form.value)
      toast.success(t('categories.created'))
    }
    resetForm()
  } catch (e: unknown) {
    toast.error(e instanceof Error ? e.message : t('categories.failed'))
  }
}

function edit(c: { id: number; name: string; color?: string }) {
  editingId.value = c.id
  form.value = { name: c.name, color: c.color || '#3b82f6' }
}

function resetForm() {
  editingId.value = null
  form.value = { name: '', color: '#3b82f6' }
}

async function remove(id: number) {
  try {
    await taskStore.deleteCategory(id)
    toast.success(t('categories.deleted'))
    if (editingId.value === id) resetForm()
  } catch (e: unknown) {
    toast.error(e instanceof Error ? e.message : t('categories.failed'))
  }
}
</script>

<template>
  <div class="categories-page">
    <header>
      <h2>{{ t('categories.title') }}</h2>
      <p>{{ t('categories.subtitle') }}</p>
    </header>

    <form class="card form" @submit.prevent="submit">
      <input v-model="form.name" :placeholder="t('categories.namePlaceholder')" required />
      <div class="color-row">
        <label>{{ t('categories.color') }}</label>
        <input v-model="form.color" type="color" class="color-picker" />
        <span>{{ form.color }}</span>
      </div>
      <div class="form-actions">
        <button class="btn btn-primary" type="submit">
          {{ editingId ? t('categories.saveEdit') : t('categories.add') }}
        </button>
        <button v-if="editingId" class="btn btn-ghost" type="button" @click="resetForm">
          {{ t('categories.cancel') }}
        </button>
      </div>
    </form>

    <ul class="category-list">
      <li v-for="c in taskStore.categories" :key="c.id" class="card category-item">
        <span class="dot" :style="{ background: c.color || '#3b82f6' }"></span>
        <span class="name">{{ c.name }}</span>
        <div class="actions">
          <button class="btn btn-ghost sm" @click="edit(c)">{{ t('categories.edit') }}</button>
          <button class="btn btn-ghost sm" @click="remove(c.id)">{{ t('common.delete') }}</button>
        </div>
      </li>
    </ul>
  </div>
</template>

<style scoped>
header p {
  color: var(--muted);
  margin: 0.25rem 0 1.5rem;
}

.form {
  display: grid;
  gap: 0.75rem;
  margin-bottom: 1.5rem;
}

.color-row {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  font-size: 0.9rem;
  color: var(--muted);
}

.color-picker {
  width: 48px;
  height: 32px;
  padding: 0;
  border: none;
}

.form-actions {
  display: flex;
  gap: 0.5rem;
}

.category-list {
  list-style: none;
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.category-item {
  display: flex;
  align-items: center;
  gap: 0.75rem;
}

.dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
  flex-shrink: 0;
}

.name {
  flex: 1;
  font-weight: 600;
}

.actions {
  display: flex;
  gap: 0.35rem;
}

.sm {
  padding: 0.25rem 0.5rem;
  font-size: 0.75rem;
}
</style>
