import { useEffect } from 'react';
import { Link } from 'react-router-dom';
import { useTestRunStore } from '../../stores/testRunStore';

interface Props {
  projectId: string;
}

export default function RecentTestRunsTable({ projectId }: Props) {
  const { testRuns, loading, fetchTestRuns } = useTestRunStore();

  useEffect(() => {
    if (projectId) {
      fetchTestRuns({ projectId, page: 0, size: 5 });
    }
  }, [projectId, fetchTestRuns]);

  return (
    <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
      <h3 className="text-lg font-semibold text-gray-800 mb-4">Recent Test Runs</h3>
      {loading ? (
        <p className="text-gray-400 text-sm text-center py-8">Loading...</p>
      ) : testRuns.length === 0 ? (
        <p className="text-gray-400 text-sm text-center py-8">No test runs yet</p>
      ) : (
        <div className="overflow-x-auto">
          <table className="w-full text-sm">
            <thead>
              <tr className="text-left text-gray-500 border-b">
                <th className="pb-3 font-medium">Build</th>
                <th className="pb-3 font-medium">Environment</th>
                <th className="pb-3 font-medium">Total</th>
                <th className="pb-3 font-medium">Passed</th>
                <th className="pb-3 font-medium">Failed</th>
                <th className="pb-3 font-medium">Time</th>
              </tr>
            </thead>
            <tbody>
              {testRuns.map((run) => (
                <tr key={run.id} className="border-b border-gray-50 hover:bg-gray-50">
                  <td className="py-3">
                    <Link to={`/test-runs/${run.id}`} className="text-primary-600 hover:underline font-medium">
                      {run.buildId}
                    </Link>
                  </td>
                  <td className="py-3">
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
                  <td className="py-3">{run.totalTests}</td>
                  <td className="py-3 text-green-600">{run.passed}</td>
                  <td className="py-3 text-red-600">{run.failed}</td>
                  <td className="py-3 text-gray-500">{new Date(run.startTime).toLocaleDateString()}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
