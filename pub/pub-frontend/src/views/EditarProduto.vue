<template>
  <div class="container">
    <h1>Editar Produto</h1>

    <p v-if="erro" style="color: red;">
      {{ erro }}
    </p>

    <form @submit.prevent="atualizar">
      
      <input v-model="nome" placeholder="Nome" required />

      <input v-model="preco" type="number" placeholder="Preço" required />

      <input v-model="tipo" placeholder="Tipo" />

      <input v-model="descricao" placeholder="Descrição" />

      <button class="btn-primary" type="submit">Atualizar</button>
      <button class="btn-secondary" type="button" @click="voltar">Voltar</button>

    </form>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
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


// 🔍 Carregar dados do produto
const carregar = async () => {
  try {
    const response = await api.get(`/bebidas/${id}`)
    const produto = response.data

    nome.value = produto.nome
    preco.value = produto.preco
    tipo.value = produto.tipo
    descricao.value = produto.descricao

  } catch (e) {
    console.error(e)
    erro.value = 'Erro ao carregar produto'
  }
}


// 🔄 Atualizar produto
const atualizar = async () => {
  erro.value = ''

  // 🔥 validações
  if (!nome.value) {
    erro.value = 'O nome é obrigatório'
    return
  }

  if (!preco.value) {
    erro.value = 'O preço é obrigatório'
    return
  }

  if (parseFloat(preco.value) < 0) {
    erro.value = 'O preço não pode ser negativo'
    return
  }

  try {
    await api.put(`/bebidas/${id}`, {
      nome: nome.value,
      preco: parseFloat(preco.value),
      tipo: tipo.value,
      descricao: descricao.value
    })

    alert('Produto atualizado com sucesso!')
    router.push('/produtos')

  } catch (e) {
    console.error(e)
    erro.value = 'Erro ao atualizar produto'
  }
}


// 🔙 Voltar
const voltar = () => {
  router.push('/produtos')
}


onMounted(carregar)
</script>