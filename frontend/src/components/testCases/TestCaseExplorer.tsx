import { useEffect, useState } from 'react';
import api from '../../services/api';
import StackTraceViewer from './StackTraceViewer';
import type { TestCase, PagedResponse, Project } from '../../types';

export default function TestCaseExplorer() {
  const [projects, setProjects] = useState<Project[]>([]);
  const [testCases, setTestCases] = useState<TestCase[]>([]);
  const [loading, setLoading] = useState(false);
  const [query, setQuery] = useState('');
  const [projectId, setProjectId] = useState('');
  const [status, setStatus] = useState('');
  const [tag, setTag] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [selectedTestCase, setSelectedTestCase] = useState<TestCase | null>(null);

  useEffect(() => {
    api.get<PagedResponse<Project>>('/projects', { params: { page: 0, size: 50 } })
      .then(({ data }) => setProjects(data.content));
  }, []);

  useEffect(() => {
    setLoading(true);
    const params: Record<string, any> = { page, size: 20 };
    if (query) params.q = query;
    if (projectId) params.projectId = projectId;
    if (status) params.status = status;
    if (tag) params.tag = tag;

    api.get<PagedResponse<TestCase>>('/search/test-cases', { params })
      .then(({ data }) => {
        setTestCases(data.content);
        setTotalPages(data.totalPages);
      })
      .finally(() => setLoading(false));
  }, [query, projectId, status, tag, page]);

  return (
    <div className="space-y-6">
      <h1 className="text-2xl font-bold text-gray-900">Test Case Explorer</h1>

      <div className="flex flex-wrap gap-4">
        <input
          type="text"
          placeholder="Search test cases..."
          value={query}
          onChange={(e) => { setQuery(e.target.value); setPage(0); }}
          className="flex-1 min-w-[200px] px-4 py-2 border border-gray-300 rounded-lg text-sm focus:ring-2 focus:ring-primary-500 outline-none"
        />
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
          value={status}
          onChange={(e) => { setStatus(e.target.value); setPage(0); }}
          className="px-4 py-2 border border-gray-300 rounded-lg bg-white text-sm"
        >
          <option value="">All Statuses</option>
          <option value="PASS">Pass</option>
          <option value="FAIL">Fail</option>
          <option value="SKIPPED">Skipped</option>
        </select>
        <select
          value={tag}
          onChange={(e) => { setTag(e.target.value); setPage(0); }}
          className="px-4 py-2 border border-gray-300 rounded-lg bg-white text-sm"
        >
          <option value="">All Tags</option>
          <option value="API">API</option>
          <option value="UI">UI</option>
          <option value="SMOKE">Smoke</option>
          <option value="REGRESSION">Regression</option>
          <option value="INTEGRATION">Integration</option>
          <option value="E2E">E2E</option>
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
                  <th className="px-6 py-3 font-medium">Name</th>
                  <th className="px-6 py-3 font-medium">Status</th>
                  <th className="px-6 py-3 font-medium">Duration</th>
                  <th className="px-6 py-3 font-medium">Tags</th>
                  <th className="px-6 py-3 font-medium">Actions</th>
                </tr>
              </thead>
              <tbody>
                {testCases.map((tc) => (
                  <tr key={tc.id} className="border-b border-gray-50 hover:bg-gray-50">
                    <td className="px-6 py-3 font-medium text-gray-800">{tc.name}</td>
                    <td className="px-6 py-3">
                      <span className={`px-2 py-1 rounded text-xs font-medium ${
                        tc.status === 'PASS'
                          ? 'bg-green-100 text-green-700'
                          : tc.status === 'FAIL'
                            ? 'bg-red-100 text-red-700'
                            : 'bg-yellow-100 text-yellow-700'
                      }`}>
                        {tc.status}
                      </span>
                    </td>
                    <td className="px-6 py-3 text-gray-500">{tc.executionTime}ms</td>
                    <td className="px-6 py-3">
                      <div className="flex gap-1 flex-wrap">
                        {tc.tags?.map((t) => (
                          <span key={t} className="px-2 py-0.5 bg-gray-100 text-gray-600 rounded text-xs">
                            {t}
                          </span>
                        ))}
                      </div>
                    </td>
                    <td className="px-6 py-3">
                      {(tc.errorMessage || tc.stackTrace) && (
                        <button
                          onClick={() => setSelectedTestCase(tc)}
                          className="text-primary-600 hover:underline text-xs"
                        >
                          View Error
                        </button>
                      )}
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

      {selectedTestCase && (
        <StackTraceViewer
          stackTrace={selectedTestCase.stackTrace}
          errorMessage={selectedTestCase.errorMessage}
          onClose={() => setSelectedTestCase(null)}
        />
      )}
    </div>
  );
}
