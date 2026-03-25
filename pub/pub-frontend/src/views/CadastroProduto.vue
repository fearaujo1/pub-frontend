<template>
    <div class="container">
        <h1>Cadastro de Produto</h1>

        <button @click="voltar" class="btn-secondary">⬅ Voltar</button>
    
        <form @submit.prevent="salvar">
            <div>
                <input v-model="nome" placeholder="Nome" required>
            </div>

            <div>
                <input v-model="preco" type="number" placeholder="Preço" required>
            </div>

            <div>
                <input v-model="tipo" placeholder="Tipo">
            </div>

            <div>
                <input v-model="descricao" placeholder="Descrição">
            </div>

            <button type="submit" class="btn-primary">Salvar</button>
        </form>

        <p v-if="erro" style="color: red;">
            {{ erro }}
        </p>
    </div>
</template>

<script setup> 
import { ref } from 'vue'
import api from '../services/api'
import { useRouter } from 'vue-router'

const nome = ref('')
const preco = ref(0)
const tipo = ref('')
const descricao = ref('')
const erro = ref('')

const router = useRouter()

const salvar = async () => {
    erro.value = ''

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
        await api.post('/bebidas', {
            nome: nome.value.trim(),
            preco: parseFloat(preco.value),
            tipo: tipo.value,
            descricao: descricao.value
        })

        nome.value = ''
        preco.value = ''
        tipo.value = ''
        descricao.value = ''

        alert('Produto cadastrado com sucesso!')

    } catch (e) {
        console.error(e)
        alert('Erro ao cadastrar produto')
    }
}

const voltar = () => {
    router.push('/produtos')
}

</script>