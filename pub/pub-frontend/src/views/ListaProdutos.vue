<template>
  <div class="produtos-wrapper">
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

      <div class="top-actions">
        <button class="btn-secondary" @click="logout">
          <svg viewBox="0 0 20 20" fill="none">
            <path d="M7 3H4a1 1 0 00-1 1v12a1 1 0 001 1h3M13 14l3-4-3-4M16 10H7" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
          Sair
        </button>
        <button class="btn-primary" @click="irParaCadastro">
          <svg viewBox="0 0 20 20" fill="none">
            <path d="M10 4v12M4 10h12" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
          </svg>
          Novo Produto
        </button>
      </div>
    </header>

    <div class="content">
      <div class="search-row">
        <div class="search-wrapper">
          <svg class="search-icon" viewBox="0 0 20 20" fill="none">
            <circle cx="8.5" cy="8.5" r="5" stroke="currentColor" stroke-width="1.5"/>
            <path d="M15 15l-2.5-2.5" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
          </svg>
          <input v-model="busca" type="text" placeholder="Buscar bebida ou tipo..." class="search-input" />
          <transition name="fade">
            <button v-if="busca" class="clear-search" @click="busca = ''" aria-label="Limpar busca">
              <svg viewBox="0 0 20 20" fill="none">
                <path d="M6 6l8 8M14 6l-8 8" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
              </svg>
            </button>
          </transition>
        </div>
        <span class="result-count">
          {{ produtosFiltrados.length }} {{ produtosFiltrados.length === 1 ? 'produto' : 'produtos' }}
        </span>
      </div>

      <transition name="fade" mode="out-in">
        <div v-if="produtosFiltrados.length === 0" class="empty-state" key="empty">
          <div class="empty-icon">🍺</div>
          <p class="empty-title">Nenhuma bebida encontrada</p>
          <p class="empty-sub">Tente outro termo ou adicione um novo produto</p>
        </div>

        <ul v-else class="produto-grid" key="list">
          <li
            v-for="produto in produtosFiltrados"
            :key="produto.id"
            class="produto-card"
          >
            <div class="card-top">
              <div class="tipo-badge">{{ produto.tipo }}</div>
              <div class="card-actions">
                <button class="btn-icon btn-edit" @click="editar(produto.id)" title="Editar">
                  <svg viewBox="0 0 20 20" fill="none">
                    <path d="M14.5 3.5l2 2L7 15H5v-2L14.5 3.5z" stroke="currentColor" stroke-width="1.5" stroke-linejoin="round"/>
                  </svg>
                </button>
                <button class="btn-icon btn-delete" @click="deletar(produto.id)" title="Deletar">
                  <svg viewBox="0 0 20 20" fill="none">
                    <path d="M5 7h10M8 7V5h4v2M8 10v5M12 10v5M6 7l1 9h6l1-9" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
                  </svg>
                </button>
              </div>
            </div>

            <div class="card-body">
              <h2 class="produto-nome">{{ produto.nome }}</h2>
              <p class="produto-desc">{{ produto.descricao }}</p>
            </div>

            <div class="card-footer">
              <span class="produto-preco">{{ formatarPreco(produto.preco) }}</span>
            </div>
          </li>
        </ul>
      </transition>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import api from '../services/api'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const produtos = ref([])
const router = useRouter()
const busca = ref('')

const buscarProdutos = async () => {
  try {
    const response = await api.get('/bebidas')
    produtos.value = response.data
  } catch (e) {
    console.error(e)
  }
}

const deletar = async (id) => {
  const confirmar = confirm('Tem certeza que deseja deletar este produto?')
  if (!confirmar) return
  try {
    await api.delete(`/bebidas/${id}`)
    buscarProdutos()
  } catch (e) {
    console.error(e)
  }
}

const irParaCadastro = () => router.push('/produtos/novo')
const editar = (id) => router.push(`/produtos/editar/${id}`)

const produtosFiltrados = computed(() =>
  produtos.value.filter(
    (p) =>
      p.nome?.toLowerCase().includes(busca.value.toLowerCase()) ||
      p.tipo?.toLowerCase().includes(busca.value.toLowerCase())
  )
)

onMounted(() => buscarProdutos())

const formatarPreco = (preco) =>
  new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' }).format(preco || 0)

const logout = () => {
  userStore.setToken(null)
  localStorage.removeItem('token')
  router.push('/')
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

.produtos-wrapper {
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

.top-actions {
  display: flex;
  gap: 0.625rem;
  align-items: center;
}

/* ── Buttons ── */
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
  padding: 0.55rem 1rem;
}

button svg {
  width: 15px;
  height: 15px;
  flex-shrink: 0;
}

button:active { transform: scale(0.97); }

.btn-primary {
  background: linear-gradient(135deg, #7c62e0 0%, #5a3fbf 100%);
  border-color: rgba(168, 156, 240, 0.25);
  color: #fff;
}

.btn-primary:hover {
  opacity: 0.9;
  box-shadow: 0 4px 18px rgba(108, 85, 212, 0.4);
}

.btn-secondary {
  background: rgba(255, 255, 255, 0.06);
  border-color: rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.65);
}

.btn-secondary:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #f0eeff;
}

.btn-icon {
  padding: 0.4rem;
  border-radius: 7px;
  border: 1px solid transparent;
}

.btn-edit {
  background: rgba(168, 156, 240, 0.1);
  border-color: rgba(168, 156, 240, 0.18);
  color: #a89cf0;
}

.btn-edit:hover {
  background: rgba(168, 156, 240, 0.2);
  color: #c4baff;
}

.btn-delete {
  background: rgba(226, 75, 74, 0.08);
  border-color: rgba(226, 75, 74, 0.18);
  color: #f09595;
}

.btn-delete:hover {
  background: rgba(226, 75, 74, 0.18);
  color: #f7c1c1;
}

.btn-icon svg {
  width: 16px;
  height: 16px;
}

/* ── Content area ── */
.content {
  max-width: 1100px;
  margin: 0 auto;
  padding: 2rem;
}

/* ── Search ── */
.search-row {
  display: flex;
  align-items: center;
  gap: 1rem;
  margin-bottom: 1.75rem;
}

.search-wrapper {
  position: relative;
  flex: 1;
  max-width: 440px;
}

.search-icon {
  position: absolute;
  left: 13px;
  top: 50%;
  transform: translateY(-50%);
  width: 16px;
  height: 16px;
  color: rgba(255, 255, 255, 0.3);
  pointer-events: none;
}

.search-input {
  width: 100%;
  padding: 0.7rem 2.5rem 0.7rem 2.75rem;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 10px;
  color: #f0eeff;
  font-family: 'DM Sans', sans-serif;
  font-size: 0.9rem;
  outline: none;
  transition: border-color 0.2s, background 0.2s, box-shadow 0.2s;
}

.search-input::placeholder { color: rgba(255, 255, 255, 0.22); }

.search-input:hover {
  border-color: rgba(255, 255, 255, 0.18);
  background: rgba(255, 255, 255, 0.07);
}

.search-input:focus {
  border-color: rgba(168, 156, 240, 0.55);
  background: rgba(168, 156, 240, 0.05);
  box-shadow: 0 0 0 3px rgba(168, 156, 240, 0.1);
}

.clear-search {
  position: absolute;
  right: 10px;
  top: 50%;
  transform: translateY(-50%);
  background: none;
  border: none;
  padding: 3px;
  border-radius: 5px;
  color: rgba(255, 255, 255, 0.3);
  cursor: pointer;
  display: flex;
}

.clear-search:hover { color: rgba(255, 255, 255, 0.65); }
.clear-search svg { width: 14px; height: 14px; }

.result-count {
  font-size: 0.8rem;
  color: rgba(255, 255, 255, 0.3);
  font-weight: 400;
  white-space: nowrap;
}

/* ── Grid de produtos ── */
.produto-grid {
  list-style: none;
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 1rem;
}

.produto-card {
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  padding: 1.25rem;
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
  transition: border-color 0.2s, background 0.2s, transform 0.2s;
  animation: cardIn 0.35s cubic-bezier(0.22, 1, 0.36, 1) both;
}

.produto-card:hover {
  border-color: rgba(168, 156, 240, 0.2);
  background: rgba(255, 255, 255, 0.06);
  transform: translateY(-2px);
}

@keyframes cardIn {
  from { opacity: 0; transform: translateY(12px); }
  to   { opacity: 1; transform: translateY(0); }
}

.card-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.tipo-badge {
  font-size: 0.7rem;
  font-weight: 500;
  letter-spacing: 0.06em;
  text-transform: uppercase;
  color: #a89cf0;
  background: rgba(168, 156, 240, 0.12);
  border: 1px solid rgba(168, 156, 240, 0.2);
  border-radius: 6px;
  padding: 3px 9px;
}

.card-actions {
  display: flex;
  gap: 6px;
}

.card-body {
  flex: 1;
}

.produto-nome {
  font-family: 'DM Serif Display', serif;
  font-size: 1.2rem;
  font-weight: 400;
  color: #f0eeff;
  letter-spacing: -0.01em;
  margin-bottom: 0.35rem;
}

.produto-desc {
  font-size: 0.85rem;
  color: rgba(255, 255, 255, 0.4);
  font-weight: 300;
  line-height: 1.5;
}

.card-footer {
  padding-top: 0.75rem;
  border-top: 1px solid rgba(255, 255, 255, 0.07);
}

.produto-preco {
  font-size: 1.1rem;
  font-weight: 500;
  color: #5dcaa5;
  letter-spacing: -0.01em;
}

/* ── Empty state ── */
.empty-state {
  text-align: center;
  padding: 5rem 1rem;
}

.empty-icon {
  font-size: 3rem;
  margin-bottom: 1rem;
  opacity: 0.5;
}

.empty-title {
  font-family: 'DM Serif Display', serif;
  font-size: 1.25rem;
  font-weight: 400;
  color: rgba(255, 255, 255, 0.55);
  margin-bottom: 0.4rem;
}

.empty-sub {
  font-size: 0.875rem;
  color: rgba(255, 255, 255, 0.25);
}

/* ── Transitions ── */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s, transform 0.2s;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  transform: translateY(-4px);
}

/* ── Responsivo ── */
@media (max-width: 600px) {
  .top-bar { padding: 1rem; }
  .content { padding: 1.25rem 1rem; }
  .search-row { flex-wrap: wrap; }
  .top-actions .btn-secondary span { display: none; }
}
</style>