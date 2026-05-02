import apiClient from '../../api/apiClient';

export const scriptApi = {
  list:      (params) => apiClient.get('/scripts', { params }),
  get:       (id)     => apiClient.get(`/scripts/${id}`),
  create:    (data)   => apiClient.post('/scripts', data),
  update:    (id, d)  => apiClient.patch(`/scripts/${id}`, d),
  revert:    (id, v)  => apiClient.post(`/scripts/${id}/revert/${v}`),
  exportPdf: (id)     => apiClient.get(`/scripts/${id}/export/pdf`, { responseType: 'blob' }),
  status:    (id, s)  => apiClient.patch(`/scripts/${id}/status`, { status: s }),
};
