import { create } from 'zustand';
import api from '../services/api';
import type { TestRun, TestCase, PagedResponse } from '../types';

interface TestRunState {
  testRuns: TestRun[];
  selectedTestRun: TestRun | null;
  testCases: TestCase[];
  totalPages: number;
  totalElements: number;
  loading: boolean;
  fetchTestRuns: (params: { projectId?: string; environment?: string; page?: number; size?: number }) => Promise<void>;
  fetchTestRunById: (id: string) => Promise<void>;
  fetchTestCases: (testRunId: string, page?: number, size?: number) => Promise<void>;
}

export const useTestRunStore = create<TestRunState>((set) => ({
  testRuns: [],
  selectedTestRun: null,
  testCases: [],
  totalPages: 0,
  totalElements: 0,
  loading: false,

  fetchTestRuns: async (params) => {
    set({ loading: true });
    try {
      const { data } = await api.get<PagedResponse<TestRun>>('/test-runs', { params });
      set({
        testRuns: data.content,
        totalPages: data.totalPages,
        totalElements: data.totalElements,
        loading: false,
      });
    } catch {
      set({ loading: false });
    }
  },

  fetchTestRunById: async (id) => {
    set({ loading: true });
    try {
      const { data } = await api.get<TestRun>(`/test-runs/${id}`);
      set({ selectedTestRun: data, loading: false });
    } catch {
      set({ loading: false });
    }
  },

  fetchTestCases: async (testRunId, page = 0, size = 50) => {
    set({ loading: true });
    try {
      const { data } = await api.get<PagedResponse<TestCase>>(`/test-runs/${testRunId}/test-cases`, {
        params: { page, size },
      });
      set({ testCases: data.content, loading: false });
    } catch {
      set({ loading: false });
    }
  },
}));
