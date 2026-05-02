import apiClient from '../../api/apiClient';

export const roleApi = {
  listPublic:   (params)       => apiClient.get('/roles', { params }),
  get:          (id)           => apiClient.get(`/roles/${id}`),
  create:       (scriptId, d)  => apiClient.post(`/scripts/${scriptId}/roles`, d),
  update:       (id, d)        => apiClient.patch(`/roles/${id}`, d),
  transition:   (id, s)        => apiClient.patch(`/roles/${id}/status`, { status: s }),
  clone:        (id)           => apiClient.post(`/roles/${id}/clone`),
  delete:       (id)           => apiClient.delete(`/roles/${id}`),
  applications: (id, p)        => apiClient.get(`/roles/${id}/applications`, { params: p }),
  compare:      (rid, ids)     =>
    apiClient.get(`/roles/${rid}/applications/compare`, { params: { appIds: ids.join(',') } }),
};
