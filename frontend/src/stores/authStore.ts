import { create } from 'zustand';
import api from '../services/api';
import type { AuthResponse } from '../types';

interface AuthState {
  user: AuthResponse | null;
  isAuthenticated: boolean;
  loading: boolean;
  error: string | null;
  login: (tenantId: string, email: string, password: string) => Promise<void>;
  register: (tenantName: string, fullName: string, email: string, password: string) => Promise<void>;
  logout: () => void;
  initialize: () => void;
}

export const useAuthStore = create<AuthState>((set) => ({
  user: null,
  isAuthenticated: false,
  loading: false,
  error: null,

  initialize: () => {
    const stored = localStorage.getItem('user');
    const token = localStorage.getItem('token');
    if (stored && token) {
      set({ user: JSON.parse(stored), isAuthenticated: true });
    }
  },

  login: async (tenantId, email, password) => {
    set({ loading: true, error: null });
    try {
      const { data } = await api.post<AuthResponse>('/auth/login', { tenantId, email, password });
      localStorage.setItem('token', data.token);
      localStorage.setItem('user', JSON.stringify(data));
      set({ user: data, isAuthenticated: true, loading: false });
    } catch (err: any) {
      set({ error: err.response?.data?.message || 'Login failed', loading: false });
    }
  },

  register: async (tenantName, fullName, email, password) => {
    set({ loading: true, error: null });
    try {
      const { data } = await api.post<AuthResponse>('/auth/register', {
        tenantName, fullName, email, password,
      });
      localStorage.setItem('token', data.token);
      localStorage.setItem('user', JSON.stringify(data));
      set({ user: data, isAuthenticated: true, loading: false });
    } catch (err: any) {
      set({ error: err.response?.data?.message || 'Registration failed', loading: false });
    }
  },

  logout: () => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    set({ user: null, isAuthenticated: false });
  },
}));
