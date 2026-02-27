import api from './axios';

export const loginUser = (email, password) =>
  api.post('/auth/login', { email, password });
