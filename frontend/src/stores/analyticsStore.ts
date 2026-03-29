import { create } from 'zustand';
import api from '../services/api';
import type { TrendPoint, TopFailingTest } from '../types';

interface AnalyticsState {
  passFailTrend: TrendPoint[];
  failureRateByEnv: Record<string, number>;
  topFailingTests: TopFailingTest[];
  executionTimeTrend: TrendPoint[];
  loading: boolean;
  fetchPassFailTrend: (projectId: string, days?: number) => Promise<void>;
  fetchFailureRateByEnv: (projectId: string) => Promise<void>;
  fetchTopFailingTests: (projectId: string, limit?: number) => Promise<void>;
  fetchExecutionTimeTrend: (projectId: string, days?: number) => Promise<void>;
  fetchAll: (projectId: string) => Promise<void>;
}

export const useAnalyticsStore = create<AnalyticsState>((set) => ({
  passFailTrend: [],
  failureRateByEnv: {},
  topFailingTests: [],
  executionTimeTrend: [],
  loading: false,

  fetchPassFailTrend: async (projectId, days = 30) => {
    const { data } = await api.get('/analytics/pass-fail-trend', { params: { projectId, days } });
    set({ passFailTrend: data });
  },

  fetchFailureRateByEnv: async (projectId) => {
    const { data } = await api.get('/analytics/failure-rate-by-env', { params: { projectId } });
    set({ failureRateByEnv: data });
  },

  fetchTopFailingTests: async (projectId, limit = 10) => {
    const { data } = await api.get('/analytics/top-failing-tests', { params: { projectId, limit } });
    set({ topFailingTests: data });
  },

  fetchExecutionTimeTrend: async (projectId, days = 30) => {
    const { data } = await api.get('/analytics/execution-time-trend', { params: { projectId, days } });
    set({ executionTimeTrend: data });
  },

  fetchAll: async (projectId) => {
    set({ loading: true });
    try {
      const [pf, fr, tf, et] = await Promise.all([
        api.get('/analytics/pass-fail-trend', { params: { projectId, days: 30 } }),
        api.get('/analytics/failure-rate-by-env', { params: { projectId } }),
        api.get('/analytics/top-failing-tests', { params: { projectId, limit: 10 } }),
        api.get('/analytics/execution-time-trend', { params: { projectId, days: 30 } }),
      ]);
      set({
        passFailTrend: pf.data,
        failureRateByEnv: fr.data,
        topFailingTests: tf.data,
        executionTimeTrend: et.data,
        loading: false,
      });
    } catch {
      set({ loading: false });
    }
  },
}));
