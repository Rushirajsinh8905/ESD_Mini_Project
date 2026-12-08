import axios from 'axios';

export const BACKEND_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080';

const client = axios.create({
  baseURL: BACKEND_URL,
  withCredentials: true,
  withXSRFToken: true,
});

client.interceptors.response.use(
  (response) => response,
  (error) => {
    const status = error.response?.status;
    const url = error.config?.url || '';
    if (status === 401 && !url.includes('/api/auth/me')) {
      window.location.assign('/login?error=session_expired');
    }
    return Promise.reject(error);
  },
);

export default client;
