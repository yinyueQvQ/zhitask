<script setup lang="ts">
import { useI18n } from '@/i18n'

const { locale, setLocale } = useI18n()
</script>

<template>
  <div class="lang-switch" role="group" aria-label="Language">
    <button
      type="button"
      class="lang-btn"
      :class="{ active: locale === 'zh-CN' }"
      @click="setLocale('zh-CN')"
    >
      中
    </button>
    <button
      type="button"
      class="lang-btn"
      :class="{ active: locale === 'en-US' }"
      @click="setLocale('en-US')"
    >
      EN
    </button>
  </div>
</template>

<style scoped>
.lang-switch {
  display: inline-flex;
  border: 1px solid var(--border);
  border-radius: 8px;
  overflow: hidden;
}

.lang-btn {
  padding: 0.25rem 0.55rem;
  font-size: 0.75rem;
  background: transparent;
  border: none;
  color: var(--muted);
  cursor: pointer;
}

.lang-btn:hover {
  background: var(--surface-hover);
  color: var(--text);
}

.lang-btn.active {
  background: var(--primary);
  color: #fff;
}
</style>
