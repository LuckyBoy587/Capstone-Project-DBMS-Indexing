import { createContext, useContext, useState, useCallback, useEffect } from 'react';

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
  const [theme, setTheme] = useState(() => localStorage.getItem('itp_theme') || 'light');
  const [user, setUser] = useState(() => {
    const saved = localStorage.getItem('itp_user');
    return saved ? JSON.parse(saved) : null;
  });
  const [roles, setRoles] = useState(() => {
    const parsedRoles = parseJwtRoles(localStorage.getItem('itp_token'));
    const savedUserRaw = localStorage.getItem('itp_user');
    const savedUser = savedUserRaw ? JSON.parse(savedUserRaw) : null;
    if (savedUser && !parsedRoles.includes('STUDENT') && savedUser.studentId) {
      return [...parsedRoles, 'STUDENT'];
    }
    return parsedRoles;
  });

  useEffect(() => {
    localStorage.setItem('itp_theme', theme);
    document.documentElement.setAttribute('data-theme', theme);
  }, [theme]);

  const toggleTheme = useCallback(() => {
    setTheme((prev) => (prev === 'dark' ? 'light' : 'dark'));
  }, []);

  const login = useCallback((tokenValue, userData) => {
    localStorage.setItem('itp_token', tokenValue);
    localStorage.setItem('itp_user', JSON.stringify(userData));
    setToken(tokenValue);
    const parsedRoles = parseJwtRoles(tokenValue);
    const mergedRoles = userData && !parsedRoles.includes('STUDENT') && userData.studentId
      ? [...parsedRoles, 'STUDENT']
      : parsedRoles;
    setRoles(mergedRoles);
    setUser(userData);
  }, []);

  const logout = useCallback(() => {
    localStorage.removeItem('itp_token');
    localStorage.removeItem('itp_user');
    setToken(null);
    setRoles([]);
    setUser(null);
  }, []);

  return (
    <AuthContext.Provider value={{
      token,
      roles,
      theme,
      user,
      student: user?.studentId ? user : null,
      login,
      logout,
      toggleTheme
    }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
}
