import { useEffect } from 'react';
import { useParams, Link } from 'react-router-dom';
import { useTestRunStore } from '../../stores/testRunStore';

export default function TestRunDetail() {
  const { id } = useParams<{ id: string }>();
  const { selectedTestRun, testCases, loading, fetchTestRunById, fetchTestCases } = useTestRunStore();

  useEffect(() => {
    if (id) {
      fetchTestRunById(id);
      fetchTestCases(id);
    }
  }, [id, fetchTestRunById, fetchTestCases]);

  if (loading || !selectedTestRun) {
    return (
      <div className="flex items-center justify-center py-20">
        <div className="animate-spin rounded-full h-8 w-8 border-b-2 border-primary-600" />
      </div>
    );
  }

  const run = selectedTestRun;

  return (
    <div className="space-y-6">
      <div className="flex items-center gap-4">
        <Link to="/test-runs" className="text-primary-600 hover:underline text-sm">&larr; Back</Link>
        <h1 className="text-2xl font-bold text-gray-900">Build: {run.buildId}</h1>
      </div>

      <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
        <div className="bg-white rounded-xl p-4 shadow-sm border">
          <p className="text-sm text-gray-500">Total Tests</p>
          <p className="text-2xl font-bold">{run.totalTests}</p>
        </div>
        <div className="bg-white rounded-xl p-4 shadow-sm border">
          <p className="text-sm text-gray-500">Passed</p>
          <p className="text-2xl font-bold text-green-600">{run.passed}</p>
        </div>
        <div className="bg-white rounded-xl p-4 shadow-sm border">
          <p className="text-sm text-gray-500">Failed</p>
          <p className="text-2xl font-bold text-red-600">{run.failed}</p>
        </div>
        <div className="bg-white rounded-xl p-4 shadow-sm border">
          <p className="text-sm text-gray-500">Skipped</p>
          <p className="text-2xl font-bold text-yellow-600">{run.skipped}</p>
        </div>
      </div>

      <div className="bg-white rounded-xl shadow-sm border">
        <div className="px-6 py-4 border-b bg-gray-50">
          <h2 className="font-semibold text-gray-800">Test Cases</h2>
        </div>
        <div className="overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="text-left text-gray-500 border-b">
                <th className="px-6 py-3 font-medium">Name</th>
                <th className="px-6 py-3 font-medium">Status</th>
                <th className="px-6 py-3 font-medium">Duration</th>
                <th className="px-6 py-3 font-medium">Tags</th>
                <th className="px-6 py-3 font-medium">Error</th>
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
                      {tc.tags?.map((tag) => (
                        <span key={tag} className="px-2 py-0.5 bg-gray-100 text-gray-600 rounded text-xs">
                          {tag}
                        </span>
                      ))}
                    </div>
                  </td>
                  <td className="px-6 py-3 text-red-600 text-xs max-w-xs truncate">
                    {tc.errorMessage}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
