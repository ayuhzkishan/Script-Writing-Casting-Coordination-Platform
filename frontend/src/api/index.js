import apiClient from './apiClient';

export const authApi = {
  register: (data) => apiClient.post('/auth/register', data),
  login: (data) => apiClient.post('/auth/login', data),
  logout: () => apiClient.delete('/auth/session'),
  refresh: () => apiClient.post('/auth/refresh'),
  verifyEmail: (token) => apiClient.get(`/auth/verify?token=${token}`),
};

export const scriptsApi = {
  list: (params) => apiClient.get('/scripts', { params }),
  get: (id) => apiClient.get(`/scripts/${id}`),
  create: (data) => apiClient.post('/scripts', data),
  update: (id, data) => apiClient.patch(`/scripts/${id}`, data),
  delete: (id) => apiClient.delete(`/scripts/${id}`),
  versions: (id) => apiClient.get(`/scripts/${id}/versions`),
  revert: (id, version) => apiClient.post(`/scripts/${id}/revert/${version}`),
  transitionStatus: (id, status) => apiClient.post(`/scripts/${id}/status`, { status }),
};

export const rolesApi = {
  list: (params) => apiClient.get('/roles', { params }),
  get: (id) => apiClient.get(`/roles/${id}`),
  create: (scriptId, data) => apiClient.post(`/scripts/${scriptId}/roles`, data),
  update: (id, data) => apiClient.patch(`/roles/${id}`, data),
  delete: (id) => apiClient.delete(`/roles/${id}`),
  clone: (id) => apiClient.post(`/roles/${id}/clone`),
  transitionStatus: (id, status) => apiClient.post(`/roles/${id}/status`, { status }),
};

export const applicationsApi = {
  apply: (roleId, data) => apiClient.post(`/roles/${roleId}/applications`, data),
  myApplications: (params) => apiClient.get('/applications/my', { params }),
  getRoleApplications: (roleId, params) => apiClient.get(`/roles/${roleId}/applications`, { params }),
  withdraw: (id) => apiClient.post(`/applications/${id}/withdraw`),
  reject: (id) => apiClient.post(`/applications/${id}/reject`),
  bulkShortlist: (data) => apiClient.post('/applications/bulk-shortlist', data),
  compare: (roleId, appIds) => apiClient.get(`/roles/${roleId}/applications/compare`, { params: { appIds } }),
};

export const auditionsApi = {
  createSlot: (data) => apiClient.post('/audition-slots', data),
  listSlots: (params) => apiClient.get('/audition-slots', { params }),
  assignActor: (data) => apiClient.post('/auditions', data),
  confirmAudition: (id) => apiClient.patch(`/auditions/${id}/confirm`),
  reschedule: (id, data) => apiClient.patch(`/auditions/${id}/reschedule`, data),
  cancel: (id) => apiClient.patch(`/auditions/${id}/cancel`),
  recordResult: (id, data) => apiClient.patch(`/auditions/${id}/result`, data),
  myAuditions: () => apiClient.get('/auditions/my'),
};

export const actorProfileApi = {
  get: (actorId) => apiClient.get(`/actors/${actorId}/profile`),
  update: (actorId, data) => apiClient.put(`/actors/${actorId}/profile`, data),
  searchActors: (params) => apiClient.get('/actors', { params }),
  getUploadUrl: (actorId) => apiClient.post(`/actors/${actorId}/profile/upload-url`),
  confirmUpload: (actorId, data) => apiClient.post(`/actors/${actorId}/profile/confirm-upload`, data),
};

export const feedbackApi = {
  create: (auditionId, data) => apiClient.post(`/auditions/${auditionId}/feedback`, data),
  get: (auditionId) => apiClient.get(`/auditions/${auditionId}/feedback`),
  myFeedback: (auditionId) => apiClient.get(`/auditions/${auditionId}/feedback/my`),
  publish: (id) => apiClient.post(`/feedback/${id}/publish`),
  updateStatus: (id, status) => apiClient.patch(`/feedback/${id}/status`, { status }),
};

export const notificationsApi = {
  list: (params) => apiClient.get('/notifications', { params }),
  markRead: (id) => apiClient.patch(`/notifications/${id}/read`),
  markAllRead: () => apiClient.patch('/notifications/read-all'),
};

export const adminApi = {
  users: (params) => apiClient.get('/admin/users', { params }),
  updateUserStatus: (userId, data) => apiClient.patch(`/admin/users/${userId}/status`, data),
  auditLog: (params) => apiClient.get('/admin/audit-log', { params }),
  systemHealth: () => apiClient.get('/admin/system-health'),
};
