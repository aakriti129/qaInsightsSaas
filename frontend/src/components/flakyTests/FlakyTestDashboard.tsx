import { useEffect, useState } from 'react';
import { useFlakyTestStore } from '../../stores/flakyTestStore';
import api from '../../services/api';
import type { Project, PagedResponse } from '../../types';

export default function FlakyTestDashboard() {
  const { flakyTests, totalElements, loading, fetchFlakyTests } = useFlakyTestStore();
  const [projects, setProjects] = useState<Project[]>([]);
  const [projectId, setProjectId] = useState('');
  const [page, setPage] = useState(0);
  const pageSize = 20;

  useEffect(() => {
    api.get<PagedResponse<Project>>('/projects', { params: { page: 0, size: 50 } })
      .then(({ data }) => {
        setProjects(data.content);
        if (data.content.length > 0) {
          setProjectId(data.content[0].id);
        }
      });
  }, []);

  useEffect(() => {
    if (projectId) {
      fetchFlakyTests(projectId, page, pageSize);
    }
  }, [projectId, page, fetchFlakyTests]);

  const totalPages = Math.ceil(totalElements / pageSize);

  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-bold text-gray-900">Flaky Tests</h1>
        <select
          value={projectId}
          onChange={(e) => { setProjectId(e.target.value); setPage(0); }}
          className="px-4 py-2 border border-gray-300 rounded-lg bg-white text-sm"
        >
          <option value="">Select Project</option>
          {projects.map((p) => (
            <option key={p.id} value={p.id}>{p.name}</option>
          ))}
        </select>
      </div>

      <div className="bg-white rounded-xl shadow-sm border border-gray-200">
        {loading ? (
          <div className="flex items-center justify-center py-20">
            <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary-600" />
          </div>
        ) : flakyTests.length === 0 ? (
          <div className="text-center py-20">
            <p className="text-gray-400 text-lg">No flaky tests detected</p>
            <p className="text-gray-400 text-sm mt-2">
              Tests with inconsistent pass/fail results will appear here
            </p>
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead>
                <tr className="text-left text-gray-500 border-b bg-gray-50">
                  <th className="px-6 py-3 font-medium">Test Name</th>
                  <th className="px-6 py-3 font-medium">Failure Rate</th>
                  <th className="px-6 py-3 font-medium">Visual</th>
                  <th className="px-6 py-3 font-medium">Last Observed</th>
                </tr>
              </thead>
              <tbody>
                {flakyTests.map((ft) => (
                  <tr key={ft.id} className="border-b border-gray-50 hover:bg-gray-50">
                    <td className="px-6 py-4 font-medium text-gray-800">{ft.testCaseName}</td>
                    <td className="px-6 py-4">
                      <span className={`font-bold ${
                        ft.failureRate > 50 ? 'text-red-600' : ft.failureRate > 30 ? 'text-amber-600' : 'text-yellow-600'
                      }`}>
                        {ft.failureRate}%
                      </span>
                    </td>
                    <td className="px-6 py-4">
                      <div className="w-32 h-3 bg-gray-200 rounded-full overflow-hidden">
                        <div
                          className={`h-full rounded-full transition-all ${
                            ft.failureRate > 50 ? 'bg-red-500' : ft.failureRate > 30 ? 'bg-amber-500' : 'bg-yellow-400'
                          }`}
                          style={{ width: `${Math.min(ft.failureRate, 100)}%` }}
                        />
                      </div>
                    </td>
                    <td className="px-6 py-4 text-gray-500">
                      {new Date(ft.lastObservedAt).toLocaleString()}
                    </td>
                  </tr>
                ))}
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
