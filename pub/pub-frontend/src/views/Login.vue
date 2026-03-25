<template>
    <div>
        <h1>Login</h1>

        <form @submit.prevent="login">
            <div>
                <input v-model="username" type="text" placeholder="Usuário" required>
            </div>  
            <div>
                <input v-model="senha" type="password" placeholder="Senha" required>
            </div>

            <button type="submit">Entrar</button>
        </form>

        <p v-if="erro">{{ erro }}</p>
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

const router = useRouter()
const userStore = useUserStore()

const login = async () => {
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
    }
}
</script>

