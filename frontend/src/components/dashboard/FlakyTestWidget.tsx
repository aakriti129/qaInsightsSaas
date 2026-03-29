import { useEffect } from 'react';
import { useFlakyTestStore } from '../../stores/flakyTestStore';

interface Props {
  projectId: string;
}

export default function FlakyTestWidget({ projectId }: Props) {
  const { flakyTests, loading, fetchFlakyTests } = useFlakyTestStore();

  useEffect(() => {
    if (projectId) {
      fetchFlakyTests(projectId, 0, 5);
    }
  }, [projectId, fetchFlakyTests]);

  return (
    <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
      <h3 className="text-lg font-semibold text-gray-800 mb-4">Flaky Tests</h3>
      {loading ? (
        <p className="text-gray-400 text-sm text-center py-8">Loading...</p>
      ) : flakyTests.length === 0 ? (
        <p className="text-gray-400 text-sm text-center py-8">No flaky tests detected</p>
      ) : (
        <ul className="space-y-3">
          {flakyTests.map((ft) => (
            <li key={ft.id} className="flex items-center justify-between p-3 bg-amber-50 rounded-lg">
              <div>
                <p className="text-sm font-medium text-gray-800 truncate max-w-xs">{ft.testCaseName}</p>
                <p className="text-xs text-gray-500">
                  Last seen: {new Date(ft.lastObservedAt).toLocaleDateString()}
                </p>
              </div>
              <div className="flex items-center gap-2">
                <div className="w-16 h-2 bg-gray-200 rounded-full overflow-hidden">
                  <div
                    className="h-full bg-amber-500 rounded-full"
                    style={{ width: `${Math.min(ft.failureRate, 100)}%` }}
                  />
                </div>
                <span className="text-sm font-semibold text-amber-600">{ft.failureRate}%</span>
              </div>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
