<script setup lang="ts">
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { useI18n } from '@/i18n'
import LanguageSwitch from '@/components/LanguageSwitch.vue'

const auth = useAuthStore()
const router = useRouter()
const route = useRoute()
const { t } = useI18n()

const nav = computed(() => [
  { path: '/dashboard', label: t('nav.dashboard'), icon: '📊' },
  { path: '/tasks', label: t('nav.tasks'), icon: '✅' },
  { path: '/ai-coach', label: t('nav.aiCoach'), icon: '🤖' },
  { path: '/categories', label: t('nav.categories'), icon: '🏷️' },
])

function logout() {
  auth.logout()
  router.push('/login')
}
</script>

<template>
  <div class="layout">
    <aside class="sidebar">
      <div class="brand-row">
        <div class="brand">{{ t('common.brand') }}</div>
        <LanguageSwitch />
      </div>
      <nav>
        <router-link
          v-for="item in nav"
          :key="item.path"
          :to="item.path"
          class="nav-item"
          :class="{ active: route.path === item.path }"
        >
          <span>{{ item.icon }}</span> {{ item.label }}
        </router-link>
      </nav>
      <div class="user-block">
        <span>{{ auth.user?.displayName }}</span>
        <button class="btn btn-ghost" @click="logout">{{ t('common.logout') }}</button>
      </div>
    </aside>
    <main class="main">
      <router-view />
    </main>
  </div>
</template>

<style scoped>
.layout {
  display: flex;
  min-height: 100vh;
}

.sidebar {
  width: 220px;
  background: var(--surface);
  border-right: 1px solid var(--border);
  display: flex;
  flex-direction: column;
  padding: 1.25rem 0.75rem;
  flex-shrink: 0;
  position: relative;
  z-index: 10;
}

.brand-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.5rem;
  padding: 0 0.5rem 1.25rem;
}

.brand {
  font-size: 1.25rem;
  font-weight: 700;
  color: var(--primary);
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding: 0.65rem 0.75rem;
  border-radius: 8px;
  color: var(--muted);
  margin-bottom: 0.25rem;
  cursor: pointer;
}

.nav-item:hover,
.nav-item.active {
  background: var(--surface-hover);
  color: var(--text);
}

.user-block {
  margin-top: auto;
  padding: 0.75rem 0.5rem;
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
  font-size: 0.85rem;
  color: var(--muted);
}

.main {
  flex: 1;
  padding: 1.5rem 2rem;
  overflow: auto;
}

@media (max-width: 768px) {
  .layout {
    flex-direction: column;
  }
  .sidebar {
    width: 100%;
    flex-direction: row;
    flex-wrap: wrap;
    align-items: center;
  }
  .brand-row {
    width: 100%;
  }
  .nav-item {
    display: inline-flex;
  }
  .user-block {
    margin-top: 0;
    margin-left: auto;
    flex-direction: row;
    align-items: center;
  }
}
</style>
