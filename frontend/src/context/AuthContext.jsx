import React, { createContext, useContext, useState, useEffect } from 'react';
import api from '../services/api';

const AuthContext = createContext();

function getStoredUser() {
  const saved =
    localStorage.getItem('mymotivator_user') ||
    localStorage.getItem('lifegrid_user') ||
    localStorage.getItem('dailytrack_user');
  try {
    return saved ? JSON.parse(saved) : null;
  } catch {
    return null;
  }
}

function getStoredToken() {
  return (
    localStorage.getItem('mymotivator_token') ||
    localStorage.getItem('lifegrid_token') ||
    localStorage.getItem('dailytrack_token')
  );
}

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(() => getStoredUser());
  const [token, setToken] = useState(() => getStoredToken());
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const initAuth = async () => {
      const storedToken = getStoredToken();
      if (storedToken) {
        try {
          const res = await api.get('/auth/me');
          setUser(res.data);
          localStorage.setItem('mymotivator_user', JSON.stringify(res.data));
        } catch (err) {
          console.warn('Session verification failed, logging out', err);
          logout();
        }
      }
      setLoading(false);
    };

    initAuth();
  }, []);

  const login = async (usernameOrEmail, password) => {
    const res = await api.post('/auth/login', { usernameOrEmail, password });
    const { token: jwtToken, ...userData } = res.data;
    localStorage.setItem('mymotivator_token', jwtToken);
    localStorage.setItem('mymotivator_user', JSON.stringify(userData));
    setToken(jwtToken);
    setUser(userData);
    return res.data;
  };

  const register = async (username, email, password) => {
    const res = await api.post('/auth/register', { username, email, password });
    const { token: jwtToken, ...userData } = res.data;
    localStorage.setItem('mymotivator_token', jwtToken);
    localStorage.setItem('mymotivator_user', JSON.stringify(userData));
    setToken(jwtToken);
    setUser(userData);
    return res.data;
  };

  const logout = () => {
    localStorage.removeItem('mymotivator_token');
    localStorage.removeItem('mymotivator_user');
    localStorage.removeItem('lifegrid_token');
    localStorage.removeItem('lifegrid_user');
    localStorage.removeItem('dailytrack_token');
    localStorage.removeItem('dailytrack_user');
    setToken(null);
    setUser(null);
  };

  return (
    <AuthContext.Provider value={{ user, token, loading, login, register, logout, isAuthenticated: !!token }}>
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => useContext(AuthContext);
