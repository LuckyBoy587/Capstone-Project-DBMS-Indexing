import { createContext, useContext, useState, useCallback } from 'react';

const AuthContext = createContext(null);

function parseJwtRoles(token) {
  if (!token) return [];
  try {
    const parts = token.split('.');
    if (parts.length !== 3) return [];

    const base64 = parts[1].replace(/-/g, '+').replace(/_/g, '/');
    const padded = base64 + '='.repeat((4 - (base64.length % 4)) % 4);
    const payload = JSON.parse(atob(padded));
    return Array.isArray(payload.roles) ? payload.roles.map(String) : [];
  } catch {
    return [];
  }
}

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => localStorage.getItem('itp_token'));
  const [student, setStudent] = useState(() => {
    const saved = localStorage.getItem('itp_student');
    return saved ? JSON.parse(saved) : null;
  });
  const [roles, setRoles] = useState(() => {
    const parsedRoles = parseJwtRoles(localStorage.getItem('itp_token'));
    const savedStudent = localStorage.getItem('itp_student');
    if (savedStudent && !parsedRoles.includes('STUDENT')) {
      return [...parsedRoles, 'STUDENT'];
    }
    return parsedRoles;
  });

  const login = useCallback((tokenValue, studentData) => {
    localStorage.setItem('itp_token', tokenValue);
    localStorage.setItem('itp_student', JSON.stringify(studentData));
    setToken(tokenValue);
    const parsedRoles = parseJwtRoles(tokenValue);
    const mergedRoles = studentData && !parsedRoles.includes('STUDENT')
      ? [...parsedRoles, 'STUDENT']
      : parsedRoles;
    setRoles(mergedRoles);
    setStudent(studentData);
  }, []);

  const logout = useCallback(() => {
    localStorage.removeItem('itp_token');
    localStorage.removeItem('itp_student');
    setToken(null);
    setRoles([]);
    setStudent(null);
  }, []);

  return (
    <AuthContext.Provider value={{ token, roles, student, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
}
