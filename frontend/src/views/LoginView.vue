<script setup lang="ts">
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const auth = useAuthStore()
const router = useRouter()
const route = useRoute()

const email = ref('')
const password = ref('')

async function onSubmit() {
  try {
    await auth.login(email.value, password.value)
    const redirect = (route.query.redirect as string) || '/dashboard'
    await router.push(redirect)
  } catch {
    // error already in store
  }
}
</script>

<template>
  <div class="page-center">
    <form class="card stack" style="width: min(420px, 100%)" @submit.prevent="onSubmit">
      <div>
        <h1 style="margin: 0 0 0.25rem">Meu Portal MEI</h1>
        <p style="margin: 0; color: var(--muted)">Entre para gerenciar seu negócio</p>
      </div>

      <div>
        <label class="label" for="email">E-mail</label>
        <input id="email" v-model="email" class="input" type="email" required autocomplete="username" />
      </div>

      <div>
        <label class="label" for="password">Senha</label>
        <input id="password" v-model="password" class="input" type="password" required autocomplete="current-password" />
      </div>

      <p v-if="auth.error" class="error">{{ auth.error }}</p>

      <button class="btn" type="submit" :disabled="auth.loading">
        {{ auth.loading ? 'Entrando…' : 'Entrar' }}
      </button>

      <p style="margin: 0; text-align: center; color: var(--muted)">
        Ainda não tem conta?
        <RouterLink to="/register">Cadastre-se</RouterLink>
      </p>
    </form>
  </div>
</template>
