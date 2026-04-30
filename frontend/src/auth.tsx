import React, { createContext, useCallback, useContext, useMemo, useState } from 'react';
import api, { setAuthToken } from './api';

type AuthResponse = {
  token: string;
  userId: number;
  email: string;
  displayName: string;
};

type AuthContextValue = {
  token: string | null;
  userId: number | null;
  email: string | null;
  displayName: string | null;
  login: (email: string, password: string) => Promise<void>;
  register: (email: string, password: string, displayName: string) => Promise<void>;
  logout: () => void;
};

const AuthContext = createContext<AuthContextValue | null>(null);

const STORAGE_KEY = 'af_token';

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [token, setToken] = useState<string | null>(() => localStorage.getItem(STORAGE_KEY));
  const [userId, setUserId] = useState<number | null>(() => {
    const raw = localStorage.getItem('af_userId');
    return raw ? Number(raw) : null;
  });
  const [email, setEmail] = useState<string | null>(() => localStorage.getItem('af_email'));
  const [displayName, setDisplayName] = useState<string | null>(() =>
    localStorage.getItem('af_displayName')
  );

  const applySession = useCallback((data: AuthResponse) => {
    setToken(data.token);
    setUserId(data.userId);
    setEmail(data.email);
    setDisplayName(data.displayName);
    localStorage.setItem(STORAGE_KEY, data.token);
    localStorage.setItem('af_userId', String(data.userId));
    localStorage.setItem('af_email', data.email);
    localStorage.setItem('af_displayName', data.displayName);
    setAuthToken(data.token);
  }, []);

  React.useEffect(() => {
    if (token) setAuthToken(token);
  }, [token]);

  const login = useCallback(
    async (e: string, password: string) => {
      const { data } = await api.post<AuthResponse>('/api/auth/login', { email: e, password });
      applySession(data);
    },
    [applySession]
  );

  const register = useCallback(
    async (e: string, password: string, name: string) => {
      const { data } = await api.post<AuthResponse>('/api/auth/register', {
        email: e,
        password,
        displayName: name,
      });
      applySession(data);
    },
    [applySession]
  );

  const logout = useCallback(() => {
    setToken(null);
    setUserId(null);
    setEmail(null);
    setDisplayName(null);
    localStorage.removeItem(STORAGE_KEY);
    localStorage.removeItem('af_userId');
    localStorage.removeItem('af_email');
    localStorage.removeItem('af_displayName');
    setAuthToken(null);
  }, []);

  const value = useMemo(
    () => ({ token, userId, email, displayName, login, register, logout }),
    [token, userId, email, displayName, login, register, logout]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth outside provider');
  return ctx;
}
