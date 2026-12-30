<script setup lang="ts">
import { onMounted, ref } from 'vue'
import http from '@/services/http'

const list = ref<any[]>([])
const error = ref('')
const loading = ref(false)
const form = ref({
  clientName: '',
  clientEmail: '',
  notes: '',
  description: 'Serviço',
  quantity: 1,
  unitPrice: 100,
})

async function load() {
  const { data } = await http.get('/quotes', { params: { size: 50 } })
  list.value = data.content || data
}

async function create() {
  error.value = ''
  loading.value = true
  try {
    await http.post('/quotes', {
      clientName: form.value.clientName,
      clientEmail: form.value.clientEmail,
      notes: form.value.notes,
      items: [{
        description: form.value.description,
        quantity: form.value.quantity,
        unitPrice: form.value.unitPrice,
      }],
    })
    form.value.clientName = ''
    await load()
  } catch (e: any) {
    error.value = e?.response?.data?.message || 'Erro ao criar orçamento'
  } finally {
    loading.value = false
  }
}

async function downloadPdf(id: string, number: string) {
  const res = await http.get(`/quotes/${id}/pdf`, { responseType: 'blob' })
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
    <h1>Orçamentos</h1>

    <form class="form" @submit.prevent="create">
      <h3>Novo orçamento</h3>
      <input v-model="form.clientName" placeholder="Nome do cliente" required />
      <input v-model="form.clientEmail" placeholder="E-mail" type="email" />
      <input v-model="form.description" placeholder="Descrição do item" required />
      <input v-model.number="form.quantity" type="number" step="0.001" min="0.001" required />
      <input v-model.number="form.unitPrice" type="number" step="0.01" min="0" required />
      <textarea v-model="form.notes" placeholder="Observações" />
      <button :disabled="loading">{{ loading ? 'Salvando…' : 'Criar orçamento' }}</button>
    </form>

    <p v-if="error" class="error">{{ error }}</p>

    <ul class="list">
      <li v-for="q in list" :key="q.id">
        <div>
          <strong>{{ q.number }}</strong> — {{ q.clientName }}
          <span class="muted">{{ q.status }} · R$ {{ q.totalAmount }}</span>
        </div>
        <button type="button" @click="downloadPdf(q.id, q.number)">PDF</button>
      </li>
    </ul>
  </div>
</template>

<style scoped>
.page { max-width: 720px; margin: 0 auto; padding: 1.5rem; }
.form { display: grid; gap: .5rem; margin-bottom: 1.5rem; }
input, textarea, button { padding: .6rem .75rem; font: inherit; }
button { background: #0b5fff; color: #fff; border: 0; border-radius: 8px; cursor: pointer; }
.list { list-style: none; padding: 0; display: grid; gap: .75rem; }
.list li { display: flex; justify-content: space-between; gap: 1rem; background: #f6f8fb; padding: .75rem 1rem; border-radius: 10px; }
.muted { display: block; color: #667; font-size: .9rem; }
.error { color: #b00020; }
</style>
