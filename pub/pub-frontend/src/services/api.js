import axios from 'axios';
import { useUserStore } from '../stores/user';

const api = axios.create({
    baseURL: 'http://localhost:8080',
})

// Interceptor para enviar token automaticamente
api.interceptors.request.use(config => {
    const userStore = useUserStore();

    if (userStore.token) {
        config.headers.Authorization = `Bearer ${userStore.token}`;
    }
    return config;
})

export default api;