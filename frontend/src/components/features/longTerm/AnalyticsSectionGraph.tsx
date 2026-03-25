import {
  LineChart,
  ResponsiveContainer,
  XAxis,
  YAxis,
  Line,
  Tooltip,
  Legend,
} from 'recharts';
import type { MergedGraphData } from '../../../types/graph';

interface GraphProps {
  data: MergedGraphData[];
}

export const AnalyticsSectionGraph = ({ data }: GraphProps) => {
  return (
    <ResponsiveContainer className="bg-bg-tertiary size-full rounded-md">
      <LineChart
        data={data}
        margin={{ top: 10, right: 0, left: 0, bottom: 10 }}
      >
        <XAxis dataKey="label" stroke="#f3f4f6" tickMargin={10} />
        <YAxis
          stroke="#f3f4f6"
          domain={['auto', 'auto']}
          padding={{ top: 20, bottom: 20 }}
          tickMargin={10}
        />
        <Tooltip
          contentStyle={{ backgroundColor: '#f3f4f6', borderRadius: '8px' }}
          itemStyle={{ margin: 0, padding: '1px 0' }}
          labelStyle={{ display: 'none' }}
        />
        <Legend
          layout="vertical"
          align="right"
          verticalAlign="top"
          wrapperStyle={{ marginLeft: '10px' }}
        />
        <Line
          type="monotone"
          dataKey="radar"
          stroke="#8884d8"
          strokeWidth={2}
        />
        <Line type="monotone" dataKey="cctv" stroke="#82ca9d" strokeWidth={2} />
      </LineChart>
    </ResponsiveContainer>
  );
};
