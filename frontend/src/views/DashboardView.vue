<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const router = useRouter()
const loading = ref(true)
const loadError = ref<string | null>(null)

onMounted(async () => {
  try {
    await auth.loadProfile()
  } catch {
    loadError.value = 'Não foi possível carregar o perfil'
  } finally {
    loading.value = false
  }
})

function logout() {
  auth.logout()
  router.push('/login')
}
</script>

<template>
  <div style="max-width: 960px; margin: 0 auto; padding: 1.5rem">
    <header style="display: flex; justify-content: space-between; align-items: center; gap: 1rem; margin-bottom: 1.5rem">
      <div>
        <h1 style="margin: 0">Dashboard</h1>
        <p style="margin: 0.25rem 0 0; color: var(--muted)">Visão inicial do Meu Portal MEI</p>
      </div>
      <div style="display: flex; gap: 0.75rem">
        <RouterLink class="btn" to="/perfil" style="background: white; color: var(--primary); border: 1px solid var(--border)">Perfil MEI</RouterLink>
        <button class="btn" type="button" @click="logout">Sair</button>
      </div>
    </header>

    <div v-if="loading" class="card">Carregando…</div>
    <div v-else-if="loadError" class="card error">{{ loadError }}</div>
    <div v-else class="stack">
      <section class="card">
        <h2 style="margin-top: 0">Olá, {{ auth.profile?.mei?.legalName || 'MEI' }}</h2>
        <p style="color: var(--muted); margin-bottom: 0">
          Conta: {{ auth.profile?.email }} · Plano: <strong>{{ auth.profile?.plan?.planCode }}</strong>
        </p>
      </section>

      <section class="card">
        <h3 style="margin-top: 0">Limites do plano</h3>
        <ul>
          <li v-for="limit in auth.profile?.plan?.limits || []" :key="limit.resource">
            {{ limit.resource }}:
            <strong>{{ limit.limitValue == null ? 'Ilimitado' : limit.limitValue }}</strong>
            <span v-if="limit.limitValue != null"> (usado: {{ limit.used ?? 0 }})</span>
          </li>
        </ul>
        <p style="color: var(--muted); margin-bottom: 0">
          Módulos de calculadora, orçamentos, recibos e financeiro serão liberados nos próximos incrementos.
        </p>
      </section>
    </div>
  </div>
</template>
