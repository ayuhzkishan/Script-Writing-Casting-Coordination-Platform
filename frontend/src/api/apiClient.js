import axios from 'axios';

const TOKEN_KEY = 'sc_access_token';

export const getAuthToken = () => localStorage.getItem(TOKEN_KEY);
export const setAuthToken = (token) => localStorage.setItem(TOKEN_KEY, token);
export const clearAuthToken = () => localStorage.removeItem(TOKEN_KEY);

const createApiClient = (baseURL = '/api/v1') => {
  const client = axios.create({
    baseURL,
    headers: { 'Content-Type': 'application/json' },
  });

  client.interceptors.request.use((config) => {
    const token = getAuthToken();
    if (token) config.headers.Authorization = `Bearer ${token}`;
    if (['post', 'patch', 'delete', 'put'].includes(config.method)) {
      config.headers['Idempotency-Key'] = crypto.randomUUID();
    }
    return config;
  });

  client.interceptors.response.use(
    (res) => res.data.data,
    async (err) => {
      if (err.response?.status === 401) {
        clearAuthToken();
        window.location.href = '/login';
      }
      return Promise.reject(err.response?.data?.errors ?? err);
    }
  );

  return client;
};

export const apiClient = createApiClient();
export default apiClient;
