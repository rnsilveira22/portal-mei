<script setup lang="ts">
import { ref } from 'vue'
import http from '@/services/http'

const cost = ref('100')
const percent = ref('20')
const method = ref<'MARGIN' | 'MARKUP'>('MARGIN')
const result = ref<any>(null)
const error = ref('')
const loading = ref(false)

function money(v: number | string) {
  return Number(v).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' })
}

async function calculate() {
  error.value = ''
  loading.value = true
  result.value = null
  try {
    const { data } = await http.post('/pricing/calculate', {
      cost: Number(cost.value),
      percent: Number(percent.value),
      method: method.value,
    })
    result.value = data
  } catch (e: any) {
    error.value = e?.response?.data?.message || 'Não foi possível calcular'
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="page">
    <p><RouterLink to="/dashboard">← Dashboard</RouterLink></p>
    <h1>Calculadora de preços</h1>
    <p class="help">
      <strong>Margem</strong> = percentual sobre o preço de venda (Preço = Custo ÷ (1 − margem)).
      <strong>Markup</strong> = percentual sobre o custo (Preço = Custo × (1 + markup)).
    </p>

    <form class="form" @submit.prevent="calculate">
      <label>Custo (R$)
        <input v-model="cost" type="number" step="0.01" min="0" required />
      </label>
      <label>Método
        <select v-model="method">
          <option value="MARGIN">Margem</option>
          <option value="MARKUP">Markup</option>
        </select>
      </label>
      <label>Percentual (%)
        <input v-model="percent" type="number" step="0.01" min="0" required />
      </label>
      <button type="submit" :disabled="loading">{{ loading ? 'Calculando…' : 'Calcular' }}</button>
    </form>

    <p v-if="error" class="error">{{ error }}</p>

    <div v-if="result" class="result">
      <p>Método: <strong>{{ result.method }}</strong></p>
      <p>Preço sugerido: <strong>{{ money(result.suggestedPrice) }}</strong></p>
      <p>Equivalente no outro método: <strong>{{ result.equivalentOtherMethodPercent }}%</strong></p>
      <p>Composição: custo {{ money(result.breakdown.cost) }} + margem {{ money(result.breakdown.marginAmount) }} = {{ money(result.breakdown.price) }}</p>
    </div>
  </div>
</template>

<style scoped>
.page { max-width: 640px; margin: 0 auto; padding: 1.5rem; }
.help { color: #456; line-height: 1.5; }
.form { display: grid; gap: .75rem; margin: 1rem 0; }
label { display: grid; gap: .25rem; }
input, select, button { padding: .6rem .75rem; font: inherit; }
button { background: #0b5fff; color: #fff; border: 0; border-radius: 8px; cursor: pointer; }
.error { color: #b00020; }
.result { background: #f6f8fb; padding: 1rem; border-radius: 12px; }
</style>
