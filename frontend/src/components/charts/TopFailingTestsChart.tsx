import {
  BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer,
} from 'recharts';
import type { TopFailingTest } from '../../types';

interface Props {
  data: TopFailingTest[];
}

export default function TopFailingTestsChart({ data }: Props) {
  const chartData = data.map((t) => ({
    name: t.testName.length > 30 ? t.testName.substring(0, 30) + '...' : t.testName,
    failures: t.failureCount,
    fullName: t.testName,
  }));

  return (
    <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
      <h3 className="text-lg font-semibold text-gray-800 mb-4">Top Failing Tests</h3>
      {chartData.length === 0 ? (
        <p className="text-gray-400 text-sm text-center py-12">No data available</p>
      ) : (
        <ResponsiveContainer width="100%" height={300}>
          <BarChart data={chartData} layout="vertical" margin={{ left: 20 }}>
            <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" />
            <XAxis type="number" tick={{ fontSize: 12 }} />
            <YAxis type="category" dataKey="name" tick={{ fontSize: 11 }} width={180} />
            <Tooltip
              formatter={(value: number) => `${value} failures`}
              labelFormatter={(_, payload) => payload?.[0]?.payload?.fullName || ''}
            />
            <Bar dataKey="failures" fill="#ef4444" radius={[0, 6, 6, 0]} name="Failures" />
          </BarChart>
        </ResponsiveContainer>
      )}
    </div>
  );
}
