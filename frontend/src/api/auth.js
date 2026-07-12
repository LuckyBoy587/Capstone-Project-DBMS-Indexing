import api from './axios';

// We'll use POST for the final exchange to the backend
export const loginWithGithub = (code, redirectUri) =>
  api.post('/auth/github/login', { code, redirectUri });

export const loginWithCollegeEmail = (token) =>
  api.post('/auth/college-email/login', { token });

export const registerStudent = (payload) =>
  api.post('/auth/register-student', payload);

export const verifyGoogleToken = (token) =>
  api.post('/auth/verify-google', { token });

export const loginPlacementCell = (email, password) =>
  api.post('/auth/placement-cell/login', { email, password });

export const loginFacultyMentor = (email, password) =>
  api.post('/auth/faculty-mentor/login', { email, password });

export const getDepartmentCatalog = () => api.get('/auth/departments');

