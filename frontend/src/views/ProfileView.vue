<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import * as authApi from '@/services/authApi'

const router = useRouter()
const loading = ref(true)
const saving = ref(false)
const message = ref<string | null>(null)
const error = ref<string | null>(null)

const form = reactive({
  legalName: '',
  tradeName: '',
  cnpj: '',
  email: '',
  phone: '',
  addressStreet: '',
  addressNumber: '',
  addressCity: '',
  addressState: '',
  addressZip: '',
})

onMounted(async () => {
  try {
    const mei = await authApi.fetchMei()
    Object.assign(form, {
      legalName: mei.legalName || '',
      tradeName: mei.tradeName || '',
      cnpj: mei.cnpj || '',
      email: mei.email || '',
      phone: mei.phone || '',
      addressStreet: mei.addressStreet || '',
      addressNumber: mei.addressNumber || '',
      addressCity: mei.addressCity || '',
      addressState: mei.addressState || '',
      addressZip: mei.addressZip || '',
    })
  } catch {
    error.value = 'Falha ao carregar dados do MEI'
  } finally {
    loading.value = false
  }
})

async function onSave() {
  saving.value = true
  message.value = null
  error.value = null
  try {
    await authApi.updateMei({ ...form })
    message.value = 'Dados salvos com sucesso'
  } catch {
    error.value = 'Não foi possível salvar'
  } finally {
    saving.value = false
  }
}
</script>

<template>
  <div style="max-width: 720px; margin: 0 auto; padding: 1.5rem">
    <header style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 1rem">
      <h1 style="margin: 0">Perfil do MEI</h1>
      <RouterLink to="/dashboard">Voltar</RouterLink>
    </header>

    <div v-if="loading" class="card">Carregando…</div>
    <form v-else class="card stack" @submit.prevent="onSave">
      <div>
        <label class="label">Razão social / Nome</label>
        <input v-model="form.legalName" class="input" />
      </div>
      <div>
        <label class="label">Nome fantasia</label>
        <input v-model="form.tradeName" class="input" />
      </div>
      <div>
        <label class="label">CNPJ</label>
        <input v-model="form.cnpj" class="input" placeholder="00.000.000/0000-00" />
      </div>
      <div>
        <label class="label">E-mail comercial</label>
        <input v-model="form.email" class="input" type="email" />
      </div>
      <div>
        <label class="label">Telefone</label>
        <input v-model="form.phone" class="input" />
      </div>
      <div>
        <label class="label">Endereço</label>
        <input v-model="form.addressStreet" class="input" placeholder="Rua" />
      </div>
      <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 0.75rem">
        <div>
          <label class="label">Número</label>
          <input v-model="form.addressNumber" class="input" />
        </div>
        <div>
          <label class="label">CEP</label>
          <input v-model="form.addressZip" class="input" />
        </div>
      </div>
      <div style="display: grid; grid-template-columns: 2fr 1fr; gap: 0.75rem">
        <div>
          <label class="label">Cidade</label>
          <input v-model="form.addressCity" class="input" />
        </div>
        <div>
          <label class="label">UF</label>
          <input v-model="form.addressState" class="input" maxlength="2" />
        </div>
      </div>

      <p v-if="message" style="color: var(--primary); margin: 0">{{ message }}</p>
      <p v-if="error" class="error">{{ error }}</p>

      <button class="btn" type="submit" :disabled="saving">{{ saving ? 'Salvando…' : 'Salvar' }}</button>
    </form>
  </div>
</template>
