import { createContext, useContext, useState, useCallback } from 'react';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => localStorage.getItem('itp_token'));
  const [student, setStudent] = useState(() => {
    const saved = localStorage.getItem('itp_student');
    return saved ? JSON.parse(saved) : null;
  });

  const login = useCallback((tokenValue, studentData) => {
    localStorage.setItem('itp_token', tokenValue);
    localStorage.setItem('itp_student', JSON.stringify(studentData));
    setToken(tokenValue);
    setStudent(studentData);
  }, []);

  const logout = useCallback(() => {
    localStorage.removeItem('itp_token');
    localStorage.removeItem('itp_student');
    setToken(null);
    setStudent(null);
  }, []);

  return (
    <AuthContext.Provider value={{ token, student, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
}
