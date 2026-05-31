<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useI18n } from '@/i18n'
import LanguageSwitch from '@/components/LanguageSwitch.vue'

const auth = useAuthStore()
const router = useRouter()
const { t } = useI18n()
const isRegister = ref(false)
const username = ref('demo')
const email = ref('demo@zhirenwu.local')
const password = ref('demo123')
const error = ref('')
const loading = ref(false)

async function submit() {
  error.value = ''
  loading.value = true
  try {
    if (isRegister.value) {
      await auth.register(username.value, email.value, password.value)
    } else {
      await auth.login(username.value, password.value)
    }
    router.push('/dashboard')
  } catch (e: unknown) {
    error.value = e instanceof Error ? e.message : t('common.loginFailed')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <div class="login-lang">
      <LanguageSwitch />
    </div>
    <div class="login-card card">
      <h1>{{ t('common.brand') }}</h1>
      <p class="subtitle">{{ t('login.subtitle') }}</p>
      <form @submit.prevent="submit">
        <label>{{ t('login.username') }}</label>
        <input v-model="username" required autocomplete="username" />
        <template v-if="isRegister">
          <label>{{ t('login.email') }}</label>
          <input v-model="email" type="email" required />
        </template>
        <label>{{ t('login.password') }}</label>
        <input v-model="password" type="password" required autocomplete="current-password" />
        <p v-if="error" class="error">{{ error }}</p>
        <button class="btn btn-primary full" type="submit" :disabled="loading">
          {{ loading ? t('common.processing') : isRegister ? t('login.register') : t('login.login') }}
        </button>
      </form>
      <button class="link-btn" type="button" @click="isRegister = !isRegister">
        {{ isRegister ? t('login.hasAccount') : t('login.noAccount') }}
      </button>
      <p class="hint">{{ t('common.demoAccount') }}</p>
    </div>
  </div>
</template>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: radial-gradient(ellipse at top, #1e3a5f 0%, var(--bg) 55%);
  padding: 1rem;
  position: relative;
}

.login-lang {
  position: absolute;
  top: 1rem;
  right: 1rem;
}

.login-card {
  width: 100%;
  max-width: 400px;
}

h1 {
  font-size: 1.75rem;
  margin-bottom: 0.25rem;
}

.subtitle {
  color: var(--muted);
  margin-bottom: 1.5rem;
  font-size: 0.9rem;
}

form {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

label {
  font-size: 0.85rem;
  color: var(--muted);
  margin-top: 0.5rem;
}

.full {
  width: 100%;
  margin-top: 1rem;
}

.error {
  color: var(--danger);
  font-size: 0.85rem;
}

.link-btn {
  background: none;
  border: none;
  color: var(--primary);
  margin-top: 1rem;
  font-size: 0.9rem;
}

.hint {
  margin-top: 1rem;
  font-size: 0.8rem;
  color: var(--muted);
  text-align: center;
}
</style>
