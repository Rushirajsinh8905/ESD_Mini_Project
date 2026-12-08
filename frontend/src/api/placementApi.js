import client from './client';

export const listOffers = (params) => client.get('/api/admin/offers', { params }).then((r) => r.data);
export const getOffer = (offerId) => client.get(`/api/admin/offers/${offerId}`).then((r) => r.data);
export const listCandidates = (offerId, params) =>
  client.get(`/api/admin/offers/${offerId}/candidates`, { params }).then((r) => r.data);
export const getDomains = () => client.get('/api/admin/domains').then((r) => r.data);
export const getSpecialisations = (domainId) =>
  client.get('/api/admin/specialisations', { params: domainId ? { domainId } : {} }).then((r) => r.data);
export const selectApplication = (offerId, applicationId) =>
  client.put(`/api/admin/offers/${offerId}/applications/${applicationId}/select`).then((r) => r.data);
export const rejectApplication = (offerId, applicationId) =>
  client.put(`/api/admin/offers/${offerId}/applications/${applicationId}/reject`).then((r) => r.data);
export const listStudentOffers = () => client.get('/api/student/offers').then((r) => r.data);
export const applyToOffer = (offerId, body) =>
  client.post(`/api/student/offers/${offerId}/applications`, body).then((r) => r.data);
export const withdrawApplication = (offerId) =>
  client.delete(`/api/student/offers/${offerId}/applications`).then((r) => r.data);
