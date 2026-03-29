import {
  AreaChart, Area, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, Legend,
} from 'recharts';
import type { TrendPoint } from '../../types';

interface Props {
  data: TrendPoint[];
}

export default function PassFailTrendChart({ data }: Props) {
  return (
    <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
      <h3 className="text-lg font-semibold text-gray-800 mb-4">Pass/Fail Trend</h3>
      {data.length === 0 ? (
        <p className="text-gray-400 text-sm text-center py-12">No data available</p>
      ) : (
        <ResponsiveContainer width="100%" height={300}>
          <AreaChart data={data}>
            <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" />
            <XAxis dataKey="date" tick={{ fontSize: 12 }} />
            <YAxis tick={{ fontSize: 12 }} />
            <Tooltip />
            <Legend />
            <Area type="monotone" dataKey="passed" stackId="1" stroke="#22c55e" fill="#bbf7d0" name="Passed" />
            <Area type="monotone" dataKey="failed" stackId="1" stroke="#ef4444" fill="#fecaca" name="Failed" />
            <Area type="monotone" dataKey="skipped" stackId="1" stroke="#f59e0b" fill="#fef3c7" name="Skipped" />
          </AreaChart>
        </ResponsiveContainer>
      )}
    </div>
  );
}
