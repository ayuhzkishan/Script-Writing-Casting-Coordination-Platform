import apiClient from '../../api/apiClient';

export const adminApi = {
  users:         (p)        => apiClient.get('/admin/users', { params: p }),
  getUser:       (id)       => apiClient.get(`/admin/users/${id}`),
  changeStatus:  (id, s, r) => apiClient.patch(`/admin/users/${id}/status`, { status: s, reason: r }),
  deleteUser:    (id)       => apiClient.delete(`/admin/users/${id}`),
  auditLog:      (p)        => apiClient.get('/admin/audit-log', { params: p }),
  userAuditLog:  (uid, p)   => apiClient.get(`/admin/audit-log/users/${uid}`, { params: p }),
};
