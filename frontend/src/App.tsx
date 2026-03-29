import { useEffect } from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import { useAuthStore } from './stores/authStore';
import Layout from './components/layout/Layout';
import LoginPage from './components/auth/LoginPage';
import ProtectedRoute from './components/auth/ProtectedRoute';
import DashboardPage from './components/dashboard/DashboardPage';
import TestRunsPage from './components/testRuns/TestRunsPage';
import TestRunDetail from './components/testRuns/TestRunDetail';
import TestCaseExplorer from './components/testCases/TestCaseExplorer';
import FlakyTestDashboard from './components/flakyTests/FlakyTestDashboard';

function App() {
  const initialize = useAuthStore((s) => s.initialize);

  useEffect(() => {
    initialize();
  }, [initialize]);

  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route element={<ProtectedRoute />}>
        <Route element={<Layout />}>
          <Route path="/" element={<Navigate to="/dashboard" replace />} />
          <Route path="/dashboard" element={<DashboardPage />} />
          <Route path="/test-runs" element={<TestRunsPage />} />
          <Route path="/test-runs/:id" element={<TestRunDetail />} />
          <Route path="/test-cases" element={<TestCaseExplorer />} />
          <Route path="/flaky-tests" element={<FlakyTestDashboard />} />
        </Route>
      </Route>
    </Routes>
  );
}

export default App;
