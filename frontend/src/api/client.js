import axios from 'axios';

const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080/api';

const api = axios.create({
  baseURL: API_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('dianova_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (!error.response) {
      return Promise.reject({
        mensaje: 'No se pudo conectar con el servidor. Revisa tu conexión o que la API esté activa.',
        detalles: null,
        status: 0,
      });
    }

    const data = error.response.data || {};
    return Promise.reject({
      mensaje: data.mensaje || data.message || 'Ocurrió un error al procesar la solicitud.',
      detalles: data.detalles || null,
      status: error.response.status,
    });
  }
);

export default api;