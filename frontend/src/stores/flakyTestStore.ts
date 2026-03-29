import { create } from 'zustand';
import api from '../services/api';
import type { FlakyTest, PagedResponse } from '../types';

interface FlakyTestState {
  flakyTests: FlakyTest[];
  totalElements: number;
  loading: boolean;
  fetchFlakyTests: (projectId: string, page?: number, size?: number) => Promise<void>;
}

export const useFlakyTestStore = create<FlakyTestState>((set) => ({
  flakyTests: [],
  totalElements: 0,
  loading: false,

  fetchFlakyTests: async (projectId, page = 0, size = 20) => {
    set({ loading: true });
    try {
      const { data } = await api.get<PagedResponse<FlakyTest>>('/flaky-tests', {
        params: { projectId, page, size },
      });
      set({ flakyTests: data.content, totalElements: data.totalElements, loading: false });
    } catch {
      set({ loading: false });
    }
  },
}));
