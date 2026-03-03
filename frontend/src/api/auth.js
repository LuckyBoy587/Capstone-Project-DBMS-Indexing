import api from './axios';

// We'll use POST for the final exchange to the backend
export const loginWithGithub = (code) =>
  api.post('/auth/github/login', { code });
