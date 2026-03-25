import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import ListaProdutos from '../views/ListaProdutos.vue'
import CadastroProduto from '../views/CadastroProduto.vue'
import EditarProduto from '../views/EditarProduto.vue'

const routes = [ 
    { path: '/', component: Login },
    { path: '/produtos', component: ListaProdutos },
    { path: '/produtos/novo', component: CadastroProduto },
    { path: '/produtos/editar/:id', component: EditarProduto }
]

const router = createRouter({
    history: createWebHistory(),
    routes,
})

router.beforeEach((to, from, next) => {
    const token = localStorage.getItem('token')

    if (to.path !== '/' && !token) {
        next('/')
    } else {
        next()
    }
})

export default router
