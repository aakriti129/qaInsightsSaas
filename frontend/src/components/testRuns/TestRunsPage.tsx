import { useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import { useTestRunStore } from '../../stores/testRunStore';
import api from '../../services/api';
import type { Project, PagedResponse } from '../../types';

export default function TestRunsPage() {
  const { testRuns, totalPages, loading, fetchTestRuns } = useTestRunStore();
  const [projects, setProjects] = useState<Project[]>([]);
  const [projectId, setProjectId] = useState('');
  const [environment, setEnvironment] = useState('');
  const [page, setPage] = useState(0);

  useEffect(() => {
    api.get<PagedResponse<Project>>('/projects', { params: { page: 0, size: 50 } })
      .then(({ data }) => setProjects(data.content));
  }, []);

  useEffect(() => {
    const params: Record<string, any> = { page, size: 20 };
    if (projectId) params.projectId = projectId;
    if (environment) params.environment = environment;
    fetchTestRuns(params);
  }, [projectId, environment, page, fetchTestRuns]);

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-gray-900">Test Runs</h1>

      <div className="flex gap-4">
        <select
          value={projectId}
          onChange={(e) => { setProjectId(e.target.value); setPage(0); }}
          className="px-4 py-2 border border-gray-300 rounded-lg bg-white text-sm"
        >
          <option value="">All Projects</option>
          {projects.map((p) => (
            <option key={p.id} value={p.id}>{p.name}</option>
          ))}
        </select>

        <select
          value={environment}
          onChange={(e) => { setEnvironment(e.target.value); setPage(0); }}
          className="px-4 py-2 border border-gray-300 rounded-lg bg-white text-sm"
        >
          <option value="">All Environments</option>
          <option value="QA">QA</option>
          <option value="STAGING">Staging</option>
          <option value="PROD">Production</option>
        </select>
      </div>

      <div className="bg-white rounded-xl shadow-sm border border-gray-200">
        {loading ? (
          <div className="flex items-center justify-center py-20">
            <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary-600" />
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead>
                <tr className="text-left text-gray-500 border-b bg-gray-50">
                  <th className="px-6 py-3 font-medium">Build ID</th>
                  <th className="px-6 py-3 font-medium">Environment</th>
                  <th className="px-6 py-3 font-medium">Triggered By</th>
                  <th className="px-6 py-3 font-medium">Total</th>
                  <th className="px-6 py-3 font-medium">Passed</th>
                  <th className="px-6 py-3 font-medium">Failed</th>
                  <th className="px-6 py-3 font-medium">Skipped</th>
                  <th className="px-6 py-3 font-medium">Date</th>
                </tr>
              </thead>
              <tbody>
                {testRuns.map((run) => {
                  const passRate = run.totalTests > 0
                    ? ((run.passed / run.totalTests) * 100).toFixed(1)
                    : '0';
                  return (
                    <tr key={run.id} className="border-b border-gray-50 hover:bg-gray-50 transition">
                      <td className="px-6 py-4">
                        <Link to={`/test-runs/${run.id}`} className="text-primary-600 hover:underline font-medium">
                          {run.buildId}
                        </Link>
                      </td>
                      <td className="px-6 py-4">
                        <span className={`px-2 py-1 rounded text-xs font-medium ${
                          run.environment === 'PROD'
                            ? 'bg-red-100 text-red-700'
                            : run.environment === 'STAGING'
                              ? 'bg-yellow-100 text-yellow-700'
                              : 'bg-blue-100 text-blue-700'
                        }`}>
                          {run.environment}
                        </span>
                      </td>
                      <td className="px-6 py-4 text-gray-600">{run.triggeredBy}</td>
                      <td className="px-6 py-4">{run.totalTests}</td>
                      <td className="px-6 py-4 text-green-600 font-medium">{run.passed}</td>
                      <td className="px-6 py-4 text-red-600 font-medium">{run.failed}</td>
                      <td className="px-6 py-4 text-yellow-600">{run.skipped}</td>
                      <td className="px-6 py-4 text-gray-500">
                        {new Date(run.startTime).toLocaleString()}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}

        {totalPages > 1 && (
          <div className="flex items-center justify-between px-6 py-4 border-t">
            <button
              disabled={page === 0}
              onClick={() => setPage((p) => p - 1)}
              className="px-4 py-2 text-sm border rounded-lg disabled:opacity-50 hover:bg-gray-50"
            >
              Previous
            </button>
            <span className="text-sm text-gray-500">Page {page + 1} of {totalPages}</span>
            <button
              disabled={page >= totalPages - 1}
              onClick={() => setPage((p) => p + 1)}
              className="px-4 py-2 text-sm border rounded-lg disabled:opacity-50 hover:bg-gray-50"
            >
              Next
            </button>
          </div>
        )}
      </div>
    </div>
  );
}
