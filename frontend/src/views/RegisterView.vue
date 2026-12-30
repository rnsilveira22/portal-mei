<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const router = useRouter()

const name = ref('')
const email = ref('')
const password = ref('')

async function onSubmit() {
  try {
    await auth.register(name.value, email.value, password.value)
    await router.push('/dashboard')
  } catch {
    // error in store
  }
}
</script>

<template>
  <div class="page-center">
    <form class="card stack" style="width: min(420px, 100%)" @submit.prevent="onSubmit">
      <div>
        <h1 style="margin: 0 0 0.25rem">Criar conta</h1>
        <p style="margin: 0; color: var(--muted)">Comece no plano gratuito</p>
      </div>

      <div>
        <label class="label" for="name">Nome</label>
        <input id="name" v-model="name" class="input" required />
      </div>

      <div>
        <label class="label" for="email">E-mail</label>
        <input id="email" v-model="email" class="input" type="email" required />
      </div>

      <div>
        <label class="label" for="password">Senha (mín. 8 caracteres)</label>
        <input id="password" v-model="password" class="input" type="password" minlength="8" required />
      </div>

      <p v-if="auth.error" class="error">{{ auth.error }}</p>

      <button class="btn" type="submit" :disabled="auth.loading">
        {{ auth.loading ? 'Cadastrando…' : 'Cadastrar' }}
      </button>

      <p style="margin: 0; text-align: center; color: var(--muted)">
        Já tem conta?
        <RouterLink to="/login">Entrar</RouterLink>
      </p>
    </form>
  </div>
</template>
