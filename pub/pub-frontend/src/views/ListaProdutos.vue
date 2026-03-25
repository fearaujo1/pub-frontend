<template>
    <div class="container">
        <h1>🍺 Pub Manager</h1>

        <button @click="logout" class="btn-secondary">Sair</button>
        <button @click="irParaCadastro">Novo Produto</button>

        <input v-model="busca" placeholder="🔍 Buscar bebida...">

        <ul>
        <li v-for="produto in produtosFiltrados" :key="produto.id">
            <strong>{{ produto.nome }}</strong><br>
            {{ produto.tipo }} | {{ produto.descricao }} <br>
            {{ formatarPreco(produto.preco) }}

            <br><br>

            <button class="btn-danger" @click="deletar(produto.id)">Deletar</button>
            <button class="btn-secondary" @click="editar(produto.id)">Editar</button>
        </li>
        </ul>
    </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../services/api'
import { useRouter } from 'vue-router'
import { computed } from 'vue'
import { useUserStore } from '../stores/user'

const userStore = useUserStore()
const produtos = ref([])
const router = useRouter()
const busca = ref('')

const buscarProdutos = async () => {
    try {
        const response = await api.get('/bebidas')
        console.log(response.data)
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

const irParaCadastro = () => {
    router.push('/produtos/novo')
}

const produtosFiltrados = computed(() => {
    return produtos.value.filter(produto =>
        produto.nome?.toLowerCase().includes(busca.value.toLowerCase()) || produto.tipo?.toLowerCase().includes(busca.value.toLowerCase())
    )
})

const editar = (id) => {
  router.push(`/produtos/editar/${id}`)
}

onMounted(() => {
    buscarProdutos()
})

const formatarPreco = (preco) => {
    return new Intl.NumberFormat('pt-BR', {
        style: 'currency',
        currency: 'BRL'
    }).format(preco || 0)
}

const logout = () => {
    userStore.setToken(null)
    localStorage.removeItem('token')
    router.push('/')
}
</script>
