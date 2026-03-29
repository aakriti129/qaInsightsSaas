export interface AuthResponse {
  token: string;
  tenantId: string;
  email: string;
  fullName: string;
  role: string;
}

export interface Project {
  id: string;
  name: string;
  description: string;
  createdAt: string;
}

export interface TestRun {
  id: string;
  projectId: string;
  buildId: string;
  environment: 'QA' | 'STAGING' | 'PROD';
  triggeredBy: string;
  startTime: string;
  endTime: string;
  totalTests: number;
  passed: number;
  failed: number;
  skipped: number;
}

export interface TestCase {
  id: string;
  testRunId: string;
  projectId: string;
  name: string;
  status: 'PASS' | 'FAIL' | 'SKIPPED';
  executionTime: number;
  errorMessage: string | null;
  stackTrace: string | null;
  tags: string[];
}

export interface FlakyTest {
  id: string;
  testCaseName: string;
  projectId: string;
  failureRate: number;
  lastObservedAt: string;
}

export interface TrendPoint {
  date: string;
  passed: number;
  failed: number;
  skipped: number;
  avgExecutionTime?: number;
}

export interface TopFailingTest {
  testName: string;
  failureCount: number;
  projectId: string;
}

export interface PagedResponse<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  last: boolean;
}
