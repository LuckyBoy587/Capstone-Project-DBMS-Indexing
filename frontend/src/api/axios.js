import axios from 'axios';

const api = axios.create({
  baseURL: '/api',
  headers: { 'Content-Type': 'application/json' },
});

// Attach JWT token to every request
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('itp_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Handle 401 globally — redirect to login (skip for the login endpoint itself)
api.interceptors.response.use(
  (response) => response,
  (error) => {
    const isLoginRequest = error.config?.url?.includes('/auth/github/login');
    if (error.response?.status === 401 && !isLoginRequest) {
      localStorage.removeItem('itp_token');
      localStorage.removeItem('itp_student');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export default api;
