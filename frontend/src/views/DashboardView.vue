<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import http from '@/services/http'

const router = useRouter()
const auth = useAuthStore()
const loading = ref(true)
const error = ref('')
const data = ref<any>(null)

function money(v: number | string | null | undefined) {
  const n = Number(v ?? 0)
  return n.toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' })
}

async function load() {
  loading.value = true
  error.value = ''
  try {
    const { data: res } = await http.get('/dashboard')
    data.value = res
  } catch (e: any) {
    error.value = e?.response?.data?.message || 'Falha ao carregar dashboard'
  } finally {
    loading.value = false
  }
}

function logout() {
  auth.logout()
  router.push({ name: 'login' })
}

onMounted(load)
</script>

<template>
  <div class="page">
    <header class="top">
      <h1>Meu Portal MEI</h1>
      <nav>
        <RouterLink to="/dashboard">Dashboard</RouterLink>
        <RouterLink to="/calculadora">Calculadora</RouterLink>
        <RouterLink to="/orcamentos">Orçamentos</RouterLink>
        <RouterLink to="/recibos">Recibos</RouterLink>
        <RouterLink to="/financeiro">Financeiro</RouterLink>
        <RouterLink to="/perfil">Perfil</RouterLink>
        <button class="link" @click="logout">Sair</button>
      </nav>
    </header>

    <p v-if="loading">Carregando…</p>
    <p v-else-if="error" class="error">{{ error }}</p>
    <template v-else-if="data">
      <h2>Olá, {{ data.greetingName || 'MEI' }}</h2>
      <div class="cards">
        <div class="card">
          <span>Faturamento do mês</span>
          <strong>{{ money(data.monthRevenue) }}</strong>
        </div>
        <div class="card">
          <span>Despesas do mês</span>
          <strong>{{ money(data.monthExpense) }}</strong>
        </div>
        <div class="card">
          <span>Resultado financeiro</span>
          <strong>{{ money(data.monthResult) }}</strong>
        </div>
        <div class="card">
          <span>Faturamento no ano (YTD)</span>
          <strong>{{ money(data.yearToDateRevenue) }}</strong>
        </div>
        <div class="card">
          <span>Orçamentos no mês</span>
          <strong>{{ data.quotesThisMonth }}</strong>
        </div>
        <div class="card">
          <span>Recibos no mês</span>
          <strong>{{ data.receiptsThisMonth }}</strong>
        </div>
        <div class="card">
          <span>Plano</span>
          <strong>{{ data.plan?.planCode || 'FREE' }}</strong>
        </div>
      </div>
    </template>
  </div>
</template>

<style scoped>
.page { max-width: 960px; margin: 0 auto; padding: 1.5rem; }
.top { display: flex; flex-wrap: wrap; justify-content: space-between; gap: 1rem; margin-bottom: 1.5rem; }
nav { display: flex; flex-wrap: wrap; gap: .75rem; align-items: center; }
nav a, .link { color: #0b5fff; text-decoration: none; background: none; border: none; cursor: pointer; font: inherit; }
.cards { display: grid; grid-template-columns: repeat(auto-fit, minmax(180px, 1fr)); gap: 1rem; }
.card { background: #f6f8fb; border-radius: 12px; padding: 1rem; display: flex; flex-direction: column; gap: .35rem; }
.card span { color: #556; font-size: .9rem; }
.card strong { font-size: 1.25rem; }
.error { color: #b00020; }
</style>
