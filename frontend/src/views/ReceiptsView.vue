<script setup lang="ts">
import { onMounted, ref } from 'vue'
import http from '@/services/http'

const list = ref<any[]>([])
const error = ref('')
const loading = ref(false)
const form = ref({
  payerName: '',
  description: '',
  amount: 100,
  paymentMethod: 'PIX',
  issuedAt: new Date().toISOString().slice(0, 10),
})

async function load() {
  const { data } = await http.get('/receipts', { params: { size: 50 } })
  list.value = data.content || data
}

async function create() {
  error.value = ''
  loading.value = true
  try {
    await http.post('/receipts', form.value)
    form.value.payerName = ''
    form.value.description = ''
    await load()
  } catch (e: any) {
    error.value = e?.response?.data?.message || 'Erro ao criar recibo'
  } finally {
    loading.value = false
  }
}

async function downloadPdf(id: string, number: string) {
  const res = await http.get(`/receipts/${id}/pdf`, { responseType: 'blob' })
  const url = URL.createObjectURL(res.data)
  const a = document.createElement('a')
  a.href = url
  a.download = `${number}.pdf`
  a.click()
  URL.revokeObjectURL(url)
}

onMounted(() => load().catch((e) => error.value = e?.response?.data?.message || 'Falha ao listar'))
</script>

<template>
  <div class="page">
    <p><RouterLink to="/dashboard">← Dashboard</RouterLink></p>
    <h1>Recibos</h1>

    <form class="form" @submit.prevent="create">
      <h3>Novo recibo</h3>
      <input v-model="form.payerName" placeholder="Nome do pagador" required />
      <input v-model="form.description" placeholder="Descrição" required />
      <input v-model.number="form.amount" type="number" step="0.01" min="0.01" required />
      <input v-model="form.paymentMethod" placeholder="Forma de pagamento" />
      <input v-model="form.issuedAt" type="date" required />
      <button :disabled="loading">{{ loading ? 'Salvando…' : 'Emitir recibo' }}</button>
    </form>

    <p v-if="error" class="error">{{ error }}</p>

    <ul class="list">
      <li v-for="r in list" :key="r.id">
        <div>
          <strong>{{ r.number }}</strong> — {{ r.payerName }}
          <span class="muted">R$ {{ r.amount }} · {{ r.issuedAt }}</span>
        </div>
        <button type="button" @click="downloadPdf(r.id, r.number)">PDF</button>
      </li>
    </ul>
  </div>
</template>

<style scoped>
.page { max-width: 720px; margin: 0 auto; padding: 1.5rem; }
.form { display: grid; gap: .5rem; margin-bottom: 1.5rem; }
input, button { padding: .6rem .75rem; font: inherit; }
button { background: #0b5fff; color: #fff; border: 0; border-radius: 8px; cursor: pointer; }
.list { list-style: none; padding: 0; display: grid; gap: .75rem; }
.list li { display: flex; justify-content: space-between; gap: 1rem; background: #f6f8fb; padding: .75rem 1rem; border-radius: 10px; }
.muted { display: block; color: #667; font-size: .9rem; }
.error { color: #b00020; }
</style>
