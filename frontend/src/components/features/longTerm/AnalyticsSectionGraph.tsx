import { LineChart, ResponsiveContainer, XAxis, YAxis, Line } from "recharts";
import type { GraphData } from "../../../types/graph";

interface GraphProps {
  data: GraphData[];
}

export const AnalyticsSectionGraph = ({data}:GraphProps) => {
  return (
    <div className="flex flex-col w-full h-full">
        <ResponsiveContainer width="100%" height="100%" >
          <LineChart data={data} margin={{ top: 10, right: 10, left: -25, bottom: -5 }}>
            <XAxis dataKey="label" stroke="#222222" />
            <YAxis stroke="#222222" domain={['auto', 'auto']} padding={{ top: 20, bottom: 20 }} />
            {/* <Tooltip contentStyle={{ backgroundColor: '#1e2f4b', border: 'none' }} /> */}
            <Line type="monotone" dataKey="count" stroke="#8884d8" strokeWidth={2} />
          </LineChart>
        </ResponsiveContainer>
    </div>
  );
};