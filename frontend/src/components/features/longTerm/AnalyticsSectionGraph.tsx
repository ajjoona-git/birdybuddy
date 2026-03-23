import { LineChart, ResponsiveContainer, XAxis, YAxis, Line } from "recharts";
import type { GraphData } from "../../../types/graph";

interface GraphProps {
  data: GraphData[];
}

export const AnalyticsSectionGraph = ({data}:GraphProps) => {
  return (
    // width는 100%로 두고, aspect={가로/세로 비율} 값을 지정하면 동일한 비율로 줄어듭니다.
    // 기존 height="100%"가 있으면 부모 높이가 깨질 때 차트도 같이 0이 되어버립니다.
    <ResponsiveContainer className="w-full aspect-4/1" >
      <LineChart data={data} margin={{ top: 10, right: 10, left: -25, bottom: -5 }}>
        <XAxis dataKey="label" stroke="#222222" />
        <YAxis stroke="#222222" domain={['auto', 'auto']} padding={{ top: 20, bottom: 20 }} />
        {/* <Tooltip contentStyle={{ backgroundColor: '#1e2f4b', border: 'none' }} /> */}
        <Line type="monotone" dataKey="count" stroke="#8884d8" strokeWidth={2} />
      </LineChart>
    </ResponsiveContainer>
  );
};