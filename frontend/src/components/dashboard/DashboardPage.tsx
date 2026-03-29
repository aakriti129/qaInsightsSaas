import { useEffect, useState } from 'react';
import { useAnalyticsStore } from '../../stores/analyticsStore';
import api from '../../services/api';
import PassFailTrendChart from '../charts/PassFailTrendChart';
import FailureRateByEnvChart from '../charts/FailureRateByEnvChart';
import ExecutionTimeTrendChart from '../charts/ExecutionTimeTrendChart';
import TopFailingTestsChart from '../charts/TopFailingTestsChart';
import RecentTestRunsTable from './RecentTestRunsTable';
import FlakyTestWidget from './FlakyTestWidget';
import type { Project, PagedResponse } from '../../types';

export default function DashboardPage() {
  const [projects, setProjects] = useState<Project[]>([]);
  const [selectedProject, setSelectedProject] = useState<string>('');
  const analytics = useAnalyticsStore();

  useEffect(() => {
    api.get<PagedResponse<Project>>('/projects', { params: { page: 0, size: 50 } })
      .then(({ data }) => {
        setProjects(data.content);
        if (data.content.length > 0) {
          setSelectedProject(data.content[0].id);
        }
      });
  }, []);

  useEffect(() => {
    if (selectedProject) {
      analytics.fetchAll(selectedProject);
    }
  }, [selectedProject]);

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900">Dashboard</h1>
        <select
          value={selectedProject}
          onChange={(e) => setSelectedProject(e.target.value)}
          className="px-4 py-2 border border-gray-300 rounded-lg bg-white text-sm focus:ring-2 focus:ring-primary-500 outline-none"
        >
          <option value="">Select Project</option>
          {projects.map((p) => (
            <option key={p.id} value={p.id}>{p.name}</option>
          ))}
        </select>
      </div>

      {analytics.loading ? (
        <div className="flex items-center justify-center py-20">
          <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary-600" />
        </div>
      ) : (
        <>
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            <PassFailTrendChart data={analytics.passFailTrend} />
            <FailureRateByEnvChart data={analytics.failureRateByEnv} />
          </div>
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            <TopFailingTestsChart data={analytics.topFailingTests} />
            <ExecutionTimeTrendChart data={analytics.executionTimeTrend} />
          </div>
          <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
            <RecentTestRunsTable projectId={selectedProject} />
            <FlakyTestWidget projectId={selectedProject} />
          </div>
        </>
      )}
    </div>
  );
}
