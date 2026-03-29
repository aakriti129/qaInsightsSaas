import {
  LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer,
} from 'recharts';
import type { TrendPoint } from '../../types';

interface Props {
  data: TrendPoint[];
}

export default function ExecutionTimeTrendChart({ data }: Props) {
  return (
    <div className="bg-white rounded-xl shadow-sm border border-gray-200 p-6">
      <h3 className="text-lg font-semibold text-gray-800 mb-4">Avg Execution Time Trend</h3>
      {data.length === 0 ? (
        <p className="text-gray-400 text-sm text-center py-12">No data available</p>
      ) : (
        <ResponsiveContainer width="100%" height={300}>
          <LineChart data={data}>
            <CartesianGrid strokeDasharray="3 3" stroke="#f0f0f0" />
            <XAxis dataKey="date" tick={{ fontSize: 12 }} />
            <YAxis unit="ms" tick={{ fontSize: 12 }} />
            <Tooltip formatter={(value: number) => `${value.toFixed(0)}ms`} />
            <Line
              type="monotone"
              dataKey="avgExecutionTime"
              stroke="#8b5cf6"
              strokeWidth={2}
              dot={{ r: 3 }}
              name="Avg Time"
            />
          </LineChart>
        </ResponsiveContainer>
      )}
    </div>
  );
}
