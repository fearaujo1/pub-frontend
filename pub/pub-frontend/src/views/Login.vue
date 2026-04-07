<template>
  <div class="login-wrapper">
    <div class="login-card">
      <div class="login-header">
        <div class="logo-mark">
          <span></span>
          <span></span>
          <span></span>
        </div>
        <h1>Bem-vindo</h1>
        <p class="subtitle">Acesse sua conta para continuar</p>
      </div>

      <form @submit.prevent="login" class="login-form" novalidate>
        <div class="field-group">
          <label for="username">Usuário</label>
          <div class="input-wrapper">
            <svg class="input-icon" viewBox="0 0 20 20" fill="none">
              <circle cx="10" cy="7" r="3.5" stroke="currentColor" stroke-width="1.5"/>
              <path d="M3 17c0-3.314 3.134-6 7-6s7 2.686 7 6" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
            </svg>
            <input
              id="username"
              v-model="username"
              type="text"
              placeholder="Digite seu usuário"
              autocomplete="username"
              required
            />
          </div>
        </div>

        <div class="field-group">
          <label for="senha">Senha</label>
          <div class="input-wrapper">
            <svg class="input-icon" viewBox="0 0 20 20" fill="none">
              <rect x="4" y="9" width="12" height="9" rx="2" stroke="currentColor" stroke-width="1.5"/>
              <path d="M7 9V6.5a3 3 0 016 0V9" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
            </svg>
            <input
              id="senha"
              v-model="senha"
              :type="mostrarSenha ? 'text' : 'password'"
              placeholder="Digite sua senha"
              autocomplete="current-password"
              required
            />
            <button
              type="button"
              class="toggle-senha"
              @click="mostrarSenha = !mostrarSenha"
              :aria-label="mostrarSenha ? 'Ocultar senha' : 'Mostrar senha'"
            >
              <svg v-if="!mostrarSenha" viewBox="0 0 20 20" fill="none">
                <path d="M2 10s3-6 8-6 8 6 8 6-3 6-8 6-8-6-8-6z" stroke="currentColor" stroke-width="1.5"/>
                <circle cx="10" cy="10" r="2.5" stroke="currentColor" stroke-width="1.5"/>
              </svg>
              <svg v-else viewBox="0 0 20 20" fill="none">
                <path d="M3 3l14 14M8.5 8.67A2.5 2.5 0 0112.5 12M6.1 6.2C4.2 7.3 2.8 8.9 2 10c1.3 2.1 4.2 6 8 6 1.5 0 2.9-.5 4-1.3M9 4.1C9.3 4 9.7 4 10 4c3.8 0 6.7 3.9 8 6-.5.9-1.2 1.8-2 2.6" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
              </svg>
            </button>
          </div>
        </div>

        <transition name="fade">
          <div v-if="erro" class="erro-msg" role="alert">
            <svg viewBox="0 0 20 20" fill="none">
              <circle cx="10" cy="10" r="8" stroke="currentColor" stroke-width="1.5"/>
              <path d="M10 6v4M10 13.5v.5" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
            </svg>
            {{ erro }}
          </div>
        </transition>

        <button type="submit" class="btn-entrar" :class="{ loading: carregando }" :disabled="carregando">
          <span v-if="!carregando">Entrar</span>
          <span v-else class="spinner"></span>
        </button>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import api from '../services/api'
import { useUserStore } from '../stores/user'

const username = ref('')
const senha = ref('')
const erro = ref('')
const carregando = ref(false)
const mostrarSenha = ref(false)

const router = useRouter()
const userStore = useUserStore()

const login = async () => {
  erro.value = ''
  carregando.value = true
  try {
    const response = await api.post('/auth/login', {
      username: username.value,
      password: senha.value,
    })

    const token = response.data.token
    userStore.setToken(token)
    router.push('/produtos')
  } catch (err) {
    erro.value = 'Usuário ou senha inválidos'
  } finally {
    carregando.value = false
  }
}
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=DM+Sans:wght@300;400;500&family=DM+Serif+Display&display=swap');

*,
*::before,
*::after {
  box-sizing: border-box;
  margin: 0;
  padding: 0;
}

.login-wrapper {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #0f0e11;
  background-image:
    radial-gradient(ellipse 60% 50% at 30% 20%, rgba(99, 76, 183, 0.18) 0%, transparent 60%),
    radial-gradient(ellipse 50% 40% at 75% 80%, rgba(29, 158, 117, 0.12) 0%, transparent 55%);
  padding: 2rem;
  font-family: 'DM Sans', sans-serif;
}

.login-card {
  width: 100%;
  max-width: 400px;
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.09);
  border-radius: 20px;
  padding: 2.5rem 2.25rem;
  backdrop-filter: blur(12px);
  animation: slideUp 0.5s cubic-bezier(0.22, 1, 0.36, 1) both;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.login-header {
  text-align: center;
  margin-bottom: 2rem;
}

.logo-mark {
  display: inline-flex;
  gap: 5px;
  align-items: flex-end;
  margin-bottom: 1.25rem;
}

.logo-mark span {
  display: block;
  border-radius: 3px;
  background: linear-gradient(180deg, #a89cf0 0%, #6c55d4 100%);
}

.logo-mark span:nth-child(1) { width: 8px; height: 18px; opacity: 0.5; }
.logo-mark span:nth-child(2) { width: 8px; height: 28px; }
.logo-mark span:nth-child(3) { width: 8px; height: 14px; opacity: 0.5; }

h1 {
  font-family: 'DM Serif Display', serif;
  font-size: 1.75rem;
  font-weight: 400;
  color: #f0eeff;
  letter-spacing: -0.02em;
  margin-bottom: 0.35rem;
}

.subtitle {
  font-size: 0.875rem;
  color: rgba(255, 255, 255, 0.4);
  font-weight: 300;
  letter-spacing: 0.01em;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.field-group {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

label {
  font-size: 0.8rem;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.55);
  letter-spacing: 0.04em;
  text-transform: uppercase;
}

.input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.input-icon {
  position: absolute;
  left: 14px;
  width: 16px;
  height: 16px;
  color: rgba(255, 255, 255, 0.3);
  pointer-events: none;
  flex-shrink: 0;
}

input {
  width: 100%;
  padding: 0.75rem 1rem 0.75rem 2.75rem;
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 10px;
  color: #f0eeff;
  font-family: 'DM Sans', sans-serif;
  font-size: 0.9375rem;
  font-weight: 400;
  transition: border-color 0.2s, background 0.2s, box-shadow 0.2s;
  outline: none;
  -webkit-appearance: none;
}

input::placeholder {
  color: rgba(255, 255, 255, 0.22);
}

input:hover {
  border-color: rgba(255, 255, 255, 0.2);
  background: rgba(255, 255, 255, 0.08);
}

input:focus {
  border-color: rgba(168, 156, 240, 0.6);
  background: rgba(168, 156, 240, 0.06);
  box-shadow: 0 0 0 3px rgba(168, 156, 240, 0.12);
}

.toggle-senha {
  position: absolute;
  right: 12px;
  background: none;
  border: none;
  cursor: pointer;
  padding: 4px;
  display: flex;
  align-items: center;
  color: rgba(255, 255, 255, 0.3);
  border-radius: 6px;
  transition: color 0.2s;
}

.toggle-senha:hover {
  color: rgba(255, 255, 255, 0.65);
}

.toggle-senha svg {
  width: 16px;
  height: 16px;
}

.erro-msg {
  display: flex;
  align-items: center;
  gap: 8px;
  background: rgba(226, 75, 74, 0.1);
  border: 1px solid rgba(226, 75, 74, 0.3);
  border-radius: 8px;
  padding: 0.65rem 0.875rem;
  color: #f09595;
  font-size: 0.875rem;
  font-weight: 400;
}

.erro-msg svg {
  width: 15px;
  height: 15px;
  flex-shrink: 0;
}

.btn-entrar {
  margin-top: 0.5rem;
  width: 100%;
  padding: 0.8125rem;
  background: linear-gradient(135deg, #7c62e0 0%, #5a3fbf 100%);
  border: 1px solid rgba(168, 156, 240, 0.25);
  border-radius: 10px;
  color: #fff;
  font-family: 'DM Sans', sans-serif;
  font-size: 0.9375rem;
  font-weight: 500;
  letter-spacing: 0.01em;
  cursor: pointer;
  transition: opacity 0.2s, transform 0.15s, box-shadow 0.2s;
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 48px;
}

.btn-entrar:hover:not(:disabled) {
  opacity: 0.9;
  box-shadow: 0 4px 20px rgba(108, 85, 212, 0.4);
}

.btn-entrar:active:not(:disabled) {
  transform: scale(0.98);
}

.btn-entrar:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.spinner {
  width: 18px;
  height: 18px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.75s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.25s, transform 0.25s;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  transform: translateY(-6px);
}
</style>