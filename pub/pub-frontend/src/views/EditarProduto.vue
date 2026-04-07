<template>
  <div class="editar-wrapper">
    <header class="top-bar">
      <div class="brand">
        <div class="logo-mark">
          <span></span>
          <span></span>
          <span></span>
        </div>
        <div>
          <h1>Pub Manager</h1>
          <p class="brand-sub">Gestão de bebidas</p>
        </div>
      </div>
      <button class="btn-secondary" @click="voltar">
        <svg viewBox="0 0 20 20" fill="none">
          <path d="M12 15l-5-5 5-5" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>
        Voltar
      </button>
    </header>

    <div class="content">
      <transition name="fade" mode="out-in">

        <!-- Skeleton de carregamento -->
        <div v-if="carregandoDados" class="form-card" key="skeleton">
          <div class="form-header">
            <div class="skeleton skeleton-eyebrow"></div>
            <div class="skeleton skeleton-title"></div>
            <div class="skeleton skeleton-sub"></div>
          </div>
          <div class="fields">
            <div class="skeleton skeleton-field"></div>
            <div class="field-row">
              <div class="skeleton skeleton-field"></div>
              <div class="skeleton skeleton-field"></div>
            </div>
            <div class="skeleton skeleton-textarea"></div>
          </div>
        </div>

        <!-- Erro de carregamento -->
        <div v-else-if="erroCarregamento" class="form-card erro-carregamento" key="erro-load">
          <div class="erro-load-icon">
            <svg viewBox="0 0 40 40" fill="none">
              <circle cx="20" cy="20" r="17" stroke="currentColor" stroke-width="1.5"/>
              <path d="M20 12v9M20 25.5v1" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
            </svg>
          </div>
          <p class="erro-load-title">Produto não encontrado</p>
          <p class="erro-load-sub">Não foi possível carregar os dados deste produto.</p>
          <button class="btn-secondary" @click="carregar">Tentar novamente</button>
        </div>

        <!-- Formulário -->
        <div v-else class="form-card" key="form">
          <div class="form-header">
            <p class="form-eyebrow">Cardápio</p>
            <h2 class="form-title">Editar produto</h2>
            <p class="form-sub">Atualize as informações da bebida abaixo</p>
          </div>

          <form @submit.prevent="atualizar" novalidate>
            <div class="fields">
              <div class="field-group">
                <label for="nome">Nome <span class="required">*</span></label>
                <div class="input-wrapper">
                  <svg class="input-icon" viewBox="0 0 20 20" fill="none">
                    <path d="M4 6h12M4 10h8M4 14h6" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
                  </svg>
                  <input
                    id="nome"
                    v-model="nome"
                    type="text"
                    placeholder="Ex: Heineken Long Neck"
                    :class="{ 'input-error': erros.nome }"
                    @input="erros.nome = ''"
                  />
                </div>
                <transition name="field-err">
                  <span v-if="erros.nome" class="field-erro">{{ erros.nome }}</span>
                </transition>
              </div>

              <div class="field-row">
                <div class="field-group">
                  <label for="preco">Preço <span class="required">*</span></label>
                  <div class="input-wrapper">
                    <svg class="input-icon" viewBox="0 0 20 20" fill="none">
                      <path d="M10 3v14M7 6.5C7 5.12 8.34 4 10 4s3 1.12 3 2.5S11.66 9 10 9s-3 1.12-3 2.5S8.34 14 10 14s3-1.12 3-2.5" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
                    </svg>
                    <input
                      id="preco"
                      v-model="preco"
                      type="number"
                      step="0.01"
                      min="0"
                      placeholder="0,00"
                      :class="{ 'input-error': erros.preco }"
                      @input="erros.preco = ''"
                    />
                  </div>
                  <transition name="field-err">
                    <span v-if="erros.preco" class="field-erro">{{ erros.preco }}</span>
                  </transition>
                </div>

                <div class="field-group">
                  <label for="tipo">Tipo</label>
                  <div class="input-wrapper">
                    <svg class="input-icon" viewBox="0 0 20 20" fill="none">
                      <path d="M6 3h8l1 5H5L6 3zM5 8c0 4 2 7 5 9 3-2 5-5 5-9" stroke="currentColor" stroke-width="1.5" stroke-linejoin="round"/>
                    </svg>
                    <input
                      id="tipo"
                      v-model="tipo"
                      type="text"
                      placeholder="Ex: Cerveja, Drinque, Vinho"
                    />
                  </div>
                </div>
              </div>

              <div class="field-group">
                <label for="descricao">Descrição</label>
                <div class="textarea-wrapper">
                  <textarea
                    id="descricao"
                    v-model="descricao"
                    placeholder="Ex: Cerveja lager premium, 330ml, gelada"
                    rows="3"
                  ></textarea>
                </div>
                <span class="char-count">{{ descricao.length }} caracteres</span>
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

            <transition name="fade">
              <div v-if="sucesso" class="sucesso-msg" role="status">
                <svg viewBox="0 0 20 20" fill="none">
                  <circle cx="10" cy="10" r="8" stroke="currentColor" stroke-width="1.5"/>
                  <path d="M6.5 10.5l2.5 2.5 4.5-5" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
                </svg>
                Produto atualizado com sucesso!
              </div>
            </transition>

            <div class="form-actions">
              <button type="button" class="btn-secondary" @click="voltar">
                Cancelar
              </button>
              <button
                type="submit"
                class="btn-primary"
                :disabled="carregando || !alterado"
                :class="{ loading: carregando }"
              >
                <span v-if="!carregando">
                  <svg viewBox="0 0 20 20" fill="none">
                    <path d="M4 10l5 5 7-8" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
                  </svg>
                  Salvar alterações
                </span>
                <span v-else class="spinner"></span>
              </button>
            </div>

            <transition name="fade">
              <p v-if="!alterado && !carregando" class="sem-alteracoes">
                Nenhuma alteração detectada
              </p>
            </transition>
          </form>
        </div>

      </transition>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import api from '../services/api'

const route = useRoute()
const router = useRouter()

const id = route.params.id

const nome = ref('')
const preco = ref('')
const tipo = ref('')
const descricao = ref('')
const erro = ref('')
const sucesso = ref(false)
const carregando = ref(false)
const carregandoDados = ref(true)
const erroCarregamento = ref(false)

const erros = reactive({ nome: '', preco: '' })

// snapshot para detectar alterações
const original = reactive({ nome: '', preco: '', tipo: '', descricao: '' })

const alterado = computed(() =>
  nome.value !== original.nome ||
  String(preco.value) !== String(original.preco) ||
  tipo.value !== original.tipo ||
  descricao.value !== original.descricao
)

const carregar = async () => {
  carregandoDados.value = true
  erroCarregamento.value = false
  try {
    const response = await api.get(`/bebidas/${id}`)
    const produto = response.data

    nome.value = produto.nome
    preco.value = produto.preco
    tipo.value = produto.tipo ?? ''
    descricao.value = produto.descricao ?? ''

    original.nome = produto.nome
    original.preco = produto.preco
    original.tipo = produto.tipo ?? ''
    original.descricao = produto.descricao ?? ''
  } catch (e) {
    console.error(e)
    erroCarregamento.value = true
  } finally {
    carregandoDados.value = false
  }
}

const validar = () => {
  let valido = true
  erros.nome = ''
  erros.preco = ''
  erro.value = ''

  if (!nome.value.trim()) {
    erros.nome = 'O nome é obrigatório'
    valido = false
  }

  if (preco.value === '' || preco.value === null) {
    erros.preco = 'O preço é obrigatório'
    valido = false
  } else if (parseFloat(preco.value) < 0) {
    erros.preco = 'O preço não pode ser negativo'
    valido = false
  }

  return valido
}

const atualizar = async () => {
  if (!validar()) return

  carregando.value = true
  sucesso.value = false

  try {
    await api.put(`/bebidas/${id}`, {
      nome: nome.value.trim(),
      preco: parseFloat(preco.value),
      tipo: tipo.value,
      descricao: descricao.value,
    })

    original.nome = nome.value.trim()
    original.preco = preco.value
    original.tipo = tipo.value
    original.descricao = descricao.value

    sucesso.value = true
    setTimeout(() => {
      sucesso.value = false
      router.push('/produtos')
    }, 1800)
  } catch (e) {
    console.error(e)
    erro.value = 'Erro ao atualizar produto. Tente novamente.'
  } finally {
    carregando.value = false
  }
}

const voltar = () => router.push('/produtos')

onMounted(carregar)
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

.editar-wrapper {
  min-height: 100vh;
  background-color: #0f0e11;
  background-image:
    radial-gradient(ellipse 60% 40% at 10% 0%, rgba(99, 76, 183, 0.15) 0%, transparent 60%),
    radial-gradient(ellipse 40% 35% at 90% 90%, rgba(29, 158, 117, 0.1) 0%, transparent 55%);
  font-family: 'DM Sans', sans-serif;
  color: #f0eeff;
}

/* ── Top bar ── */
.top-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 1.25rem 2rem;
  border-bottom: 1px solid rgba(255, 255, 255, 0.07);
  backdrop-filter: blur(10px);
  position: sticky;
  top: 0;
  z-index: 10;
  background: rgba(15, 14, 17, 0.85);
  gap: 1rem;
}

.brand {
  display: flex;
  align-items: center;
  gap: 0.875rem;
}

.logo-mark {
  display: flex;
  gap: 4px;
  align-items: flex-end;
}

.logo-mark span {
  display: block;
  border-radius: 3px;
  background: linear-gradient(180deg, #a89cf0 0%, #6c55d4 100%);
}

.logo-mark span:nth-child(1) { width: 6px; height: 14px; opacity: 0.5; }
.logo-mark span:nth-child(2) { width: 6px; height: 22px; }
.logo-mark span:nth-child(3) { width: 6px; height: 10px; opacity: 0.5; }

h1 {
  font-family: 'DM Serif Display', serif;
  font-size: 1.25rem;
  font-weight: 400;
  color: #f0eeff;
  letter-spacing: -0.02em;
  line-height: 1.1;
}

.brand-sub {
  font-size: 0.75rem;
  color: rgba(255, 255, 255, 0.35);
  font-weight: 300;
  margin-top: 1px;
}

/* ── Content ── */
.content {
  max-width: 680px;
  margin: 0 auto;
  padding: 2.5rem 2rem;
}

/* ── Form card ── */
.form-card {
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 20px;
  padding: 2rem 2.25rem;
  animation: slideUp 0.4s cubic-bezier(0.22, 1, 0.36, 1) both;
}

@keyframes slideUp {
  from { opacity: 0; transform: translateY(16px); }
  to   { opacity: 1; transform: translateY(0); }
}

/* ── Skeleton ── */
.skeleton {
  background: linear-gradient(90deg,
    rgba(255,255,255,0.05) 0%,
    rgba(255,255,255,0.1) 50%,
    rgba(255,255,255,0.05) 100%);
  background-size: 200% 100%;
  animation: shimmer 1.4s infinite;
  border-radius: 8px;
}

@keyframes shimmer {
  0%   { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

.skeleton-eyebrow  { height: 12px; width: 80px; margin-bottom: 12px; }
.skeleton-title    { height: 28px; width: 200px; margin-bottom: 10px; border-radius: 10px; }
.skeleton-sub      { height: 14px; width: 300px; margin-bottom: 2rem; }
.skeleton-field    { height: 46px; width: 100%; border-radius: 10px; }
.skeleton-textarea { height: 90px; width: 100%; border-radius: 10px; }

.form-card .fields {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

/* ── Erro de carregamento ── */
.erro-carregamento {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  gap: 0.75rem;
  padding: 3rem 2rem;
}

.erro-load-icon {
  color: #f09595;
  opacity: 0.6;
}

.erro-load-icon svg { width: 40px; height: 40px; }

.erro-load-title {
  font-family: 'DM Serif Display', serif;
  font-size: 1.2rem;
  font-weight: 400;
  color: rgba(255, 255, 255, 0.55);
}

.erro-load-sub {
  font-size: 0.875rem;
  color: rgba(255, 255, 255, 0.25);
  margin-bottom: 0.5rem;
}

/* ── Form header ── */
.form-header {
  margin-bottom: 2rem;
  padding-bottom: 1.5rem;
  border-bottom: 1px solid rgba(255, 255, 255, 0.07);
}

.form-eyebrow {
  font-size: 0.7rem;
  font-weight: 500;
  letter-spacing: 0.1em;
  text-transform: uppercase;
  color: #a89cf0;
  margin-bottom: 0.4rem;
}

.form-title {
  font-family: 'DM Serif Display', serif;
  font-size: 1.6rem;
  font-weight: 400;
  color: #f0eeff;
  letter-spacing: -0.02em;
  margin-bottom: 0.4rem;
}

.form-sub {
  font-size: 0.875rem;
  color: rgba(255, 255, 255, 0.35);
  font-weight: 300;
  line-height: 1.5;
}

/* ── Fields ── */
.fields {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
  margin-bottom: 1.5rem;
}

.field-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 1rem;
}

.field-group {
  display: flex;
  flex-direction: column;
  gap: 0.45rem;
}

label {
  font-size: 0.78rem;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.5);
  letter-spacing: 0.04em;
  text-transform: uppercase;
}

.required {
  color: #f09595;
  margin-left: 2px;
}

.input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.input-icon {
  position: absolute;
  left: 13px;
  width: 15px;
  height: 15px;
  color: rgba(255, 255, 255, 0.28);
  pointer-events: none;
}

input {
  width: 100%;
  padding: 0.72rem 1rem 0.72rem 2.6rem;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 10px;
  color: #f0eeff;
  font-family: 'DM Sans', sans-serif;
  font-size: 0.9375rem;
  font-weight: 400;
  outline: none;
  transition: border-color 0.2s, background 0.2s, box-shadow 0.2s;
  -webkit-appearance: none;
}

input::placeholder { color: rgba(255, 255, 255, 0.2); }

input:hover {
  border-color: rgba(255, 255, 255, 0.18);
  background: rgba(255, 255, 255, 0.07);
}

input:focus {
  border-color: rgba(168, 156, 240, 0.55);
  background: rgba(168, 156, 240, 0.05);
  box-shadow: 0 0 0 3px rgba(168, 156, 240, 0.1);
}

input.input-error {
  border-color: rgba(226, 75, 74, 0.5);
  background: rgba(226, 75, 74, 0.05);
}

input.input-error:focus {
  box-shadow: 0 0 0 3px rgba(226, 75, 74, 0.1);
}

input[type="number"]::-webkit-inner-spin-button,
input[type="number"]::-webkit-outer-spin-button { -webkit-appearance: none; }
input[type="number"] { -moz-appearance: textfield; }

.textarea-wrapper { position: relative; }

textarea {
  width: 100%;
  padding: 0.75rem 1rem;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 10px;
  color: #f0eeff;
  font-family: 'DM Sans', sans-serif;
  font-size: 0.9375rem;
  font-weight: 300;
  line-height: 1.6;
  outline: none;
  resize: vertical;
  min-height: 90px;
  transition: border-color 0.2s, background 0.2s, box-shadow 0.2s;
}

textarea::placeholder { color: rgba(255, 255, 255, 0.2); }

textarea:hover {
  border-color: rgba(255, 255, 255, 0.18);
  background: rgba(255, 255, 255, 0.07);
}

textarea:focus {
  border-color: rgba(168, 156, 240, 0.55);
  background: rgba(168, 156, 240, 0.05);
  box-shadow: 0 0 0 3px rgba(168, 156, 240, 0.1);
}

.char-count {
  font-size: 0.75rem;
  color: rgba(255, 255, 255, 0.2);
  text-align: right;
}

.field-erro {
  font-size: 0.78rem;
  color: #f09595;
  font-weight: 400;
}

/* ── Feedback ── */
.erro-msg,
.sucesso-msg {
  display: flex;
  align-items: center;
  gap: 8px;
  border-radius: 9px;
  padding: 0.65rem 0.9rem;
  font-size: 0.875rem;
  margin-bottom: 1.25rem;
}

.erro-msg {
  background: rgba(226, 75, 74, 0.1);
  border: 1px solid rgba(226, 75, 74, 0.28);
  color: #f09595;
}

.sucesso-msg {
  background: rgba(93, 202, 165, 0.1);
  border: 1px solid rgba(93, 202, 165, 0.28);
  color: #5dcaa5;
}

.erro-msg svg,
.sucesso-msg svg {
  width: 15px;
  height: 15px;
  flex-shrink: 0;
}

/* ── Actions ── */
.form-actions {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 0.75rem;
  padding-top: 1.25rem;
  border-top: 1px solid rgba(255, 255, 255, 0.07);
}

.sem-alteracoes {
  text-align: right;
  font-size: 0.75rem;
  color: rgba(255, 255, 255, 0.2);
  margin-top: 0.6rem;
}

button {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-family: 'DM Sans', sans-serif;
  font-size: 0.875rem;
  font-weight: 500;
  border-radius: 9px;
  border: 1px solid transparent;
  cursor: pointer;
  transition: opacity 0.15s, transform 0.12s, box-shadow 0.15s;
  padding: 0.6rem 1.1rem;
}

button svg { width: 15px; height: 15px; flex-shrink: 0; }
button:active:not(:disabled) { transform: scale(0.97); }

.btn-primary {
  background: linear-gradient(135deg, #7c62e0 0%, #5a3fbf 100%);
  border-color: rgba(168, 156, 240, 0.25);
  color: #fff;
  min-width: 160px;
  justify-content: center;
}

.btn-primary:hover:not(:disabled) {
  opacity: 0.9;
  box-shadow: 0 4px 18px rgba(108, 85, 212, 0.4);
}

.btn-primary:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.btn-secondary {
  background: rgba(255, 255, 255, 0.06);
  border-color: rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.6);
}

.btn-secondary:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #f0eeff;
}

.spinner {
  width: 16px;
  height: 16px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.75s linear infinite;
  display: block;
}

@keyframes spin { to { transform: rotate(360deg); } }

/* ── Transitions ── */
.fade-enter-active,
.fade-leave-active { transition: opacity 0.25s, transform 0.25s; }
.fade-enter-from,
.fade-leave-to { opacity: 0; transform: translateY(-5px); }

.field-err-enter-active,
.field-err-leave-active { transition: opacity 0.18s, transform 0.18s; }
.field-err-enter-from,
.field-err-leave-to { opacity: 0; transform: translateY(-3px); }

/* ── Responsivo ── */
@media (max-width: 560px) {
  .top-bar { padding: 1rem; }
  .content { padding: 1.5rem 1rem; }
  .form-card { padding: 1.5rem 1.25rem; }
  .field-row { grid-template-columns: 1fr; }
}
</style>