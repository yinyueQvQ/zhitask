<script setup lang="ts">
import { watch } from 'vue'
import { useI18n } from '@/i18n'

const { t, locale } = useI18n()

watch(
  locale,
  () => {
    document.title = t('pageTitle')
  },
  { immediate: true }
)
</script>

<template>
  <router-view />
</template>
