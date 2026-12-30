<script setup lang="ts">
import { onMounted, ref } from 'vue'
import http from '@/services/http'

const list = ref<any[]>([])
const summary = ref<any>(null)
const error = ref('')
const loading = ref(false)
const form = ref({
  type: 'REVENUE',
  category: 'Serviços',
  amount: 100,
  entryDate: new Date().toISOString().slice(0, 10),
  description: '',
})

function money(v: number | string | null | undefined) {
  return Number(v ?? 0).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' })
}

async function load() {
  const [entries, sum] = await Promise.all([
    http.get('/financial-entries', { params: { size: 50 } }),
    http.get('/financial-summary'),
  ])
  list.value = entries.data.content || entries.data
  summary.value = sum.data
}

async function create() {
  error.value = ''
  loading.value = true
  try {
    await http.post('/financial-entries', form.value)
    form.value.description = ''
    await load()
  } catch (e: any) {
    error.value = e?.response?.data?.message || 'Erro ao lançar'
  } finally {
    loading.value = false
  }
}

onMounted(() => load().catch((e) => error.value = e?.response?.data?.message || 'Falha ao carregar'))
</script>

<template>
  <div class="page">
    <p><RouterLink to="/dashboard">← Dashboard</RouterLink></p>
    <h1>Financeiro</h1>

    <div v-if="summary" class="summary">
      <div><span>Faturamento (período)</span><strong>{{ money(summary.revenueTotal) }}</strong></div>
      <div><span>Despesas</span><strong>{{ money(summary.expenseTotal) }}</strong></div>
      <div><span>Resultado financeiro</span><strong>{{ money(summary.financialResult) }}</strong></div>
      <div><span>Faturamento no ano (YTD)</span><strong>{{ money(summary.yearToDateRevenue) }}</strong></div>
    </div>

    <form class="form" @submit.prevent="create">
      <h3>Novo lançamento</h3>
      <select v-model="form.type">
        <option value="REVENUE">Receita</option>
        <option value="EXPENSE">Despesa</option>
      </select>
      <input v-model="form.category" placeholder="Categoria" />
      <input v-model.number="form.amount" type="number" step="0.01" min="0.01" required />
      <input v-model="form.entryDate" type="date" required />
      <input v-model="form.description" placeholder="Descrição" />
      <button :disabled="loading">{{ loading ? 'Salvando…' : 'Lançar' }}</button>
    </form>

    <p v-if="error" class="error">{{ error }}</p>

    <ul class="list">
      <li v-for="e in list" :key="e.id">
        <strong>{{ e.type === 'REVENUE' ? 'Receita' : 'Despesa' }}</strong>
        — {{ money(e.amount) }}
        <span class="muted">{{ e.entryDate }} · {{ e.category || '—' }} · {{ e.description || '' }}</span>
      </li>
    </ul>
  </div>
</template>

<style scoped>
.page { max-width: 720px; margin: 0 auto; padding: 1.5rem; }
.summary { display: grid; grid-template-columns: repeat(auto-fit, minmax(160px, 1fr)); gap: .75rem; margin-bottom: 1.25rem; }
.summary > div { background: #f6f8fb; border-radius: 10px; padding: .75rem; display: grid; gap: .25rem; }
.summary span { color: #556; font-size: .85rem; }
.form { display: grid; gap: .5rem; margin-bottom: 1.5rem; }
input, select, button { padding: .6rem .75rem; font: inherit; }
button { background: #0b5fff; color: #fff; border: 0; border-radius: 8px; cursor: pointer; }
.list { list-style: none; padding: 0; display: grid; gap: .75rem; }
.list li { background: #f6f8fb; padding: .75rem 1rem; border-radius: 10px; }
.muted { display: block; color: #667; font-size: .9rem; }
.error { color: #b00020; }
</style>
