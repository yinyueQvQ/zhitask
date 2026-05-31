import { computed } from 'vue'
import { useLocaleStore, type Locale } from '@/stores/locale'
import zhCN from './locales/zh-CN'
import enUS from './locales/en-US'

const messages: Record<Locale, Record<string, unknown>> = {
  'zh-CN': zhCN,
  'en-US': enUS,
}

function resolve(obj: Record<string, unknown>, path: string): string | undefined {
  const val = path.split('.').reduce<unknown>((acc, key) => {
    if (acc && typeof acc === 'object') {
      return (acc as Record<string, unknown>)[key]
    }
    return undefined
  }, obj)
  return typeof val === 'string' ? val : undefined
}

export function useI18n() {
  const localeStore = useLocaleStore()
  const locale = computed(() => localeStore.locale)

  function t(key: string, params?: Record<string, string | number>): string {
    const text = resolve(messages[localeStore.locale], key) ?? resolve(messages['zh-CN'], key) ?? key
    if (!params) return text
    return text.replace(/\{\{(\w+)\}\}/g, (_, name) => String(params[name] ?? ''))
  }

  function tStatus(status: string): string {
    return t(`status.${status}`) !== `status.${status}` ? t(`status.${status}`) : status
  }

  function tPriority(priority: string): string {
    return t(`priority.${priority}`) !== `priority.${priority}` ? t(`priority.${priority}`) : priority
  }

  return {
    locale,
    t,
    tStatus,
    tPriority,
    setLocale: localeStore.setLocale,
    toggleLocale: localeStore.toggleLocale,
  }
}
