import api from './axios';

export const loginUser = (email, password) =>
  api.post('/auth/login', { email, password });

// We'll use POST for the final exchange to the backend
export const loginWithGithub = (code) =>
  api.post('/auth/github/login', { code });
