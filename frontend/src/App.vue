<script setup lang="ts">
import { watch } from 'vue'
import { useI18n } from '@/i18n'

import AppToast from '@/components/AppToast.vue'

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
  <AppToast />
</template>
