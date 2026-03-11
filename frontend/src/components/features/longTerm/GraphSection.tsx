import { useState } from 'react';
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer } from 'recharts';

// 컴포넌트 외부 (성능 최적화)
const CHART_DATA = [
  { name: '1월', value: 400 },
  { name: '2월', value: 300 },
  { name: '3월', value: 600 },
  { name: '4월', value: 800 },
  { name: '5월', value: 500 },
  { name: '6월', value: 700 },
  { name: '7월', value: 900 },
  { name: '8월', value: 650 },
  { name: '9월', value: 750 },
  { name: '10월', value: 950 },
  { name: '11월', value: 850 },
  { name: '12월', value: 1000 },
];

export const GraphSection = () => {
  const [activeTab, setActiveTab] = useState('전체');

  return (
    <div className="flex flex-col w-100">
      <div >
        구역 이름 | 탭 메뉴 선택 구간
      </div>

      <div className="h-[300px] w-full">
        <ResponsiveContainer width="100%" height="100%">
          <LineChart data={data}>
            <CartesianGrid strokeDasharray="3 3" stroke="#375279" />
            <XAxis dataKey="name" stroke="#e2e8f0" />
            <YAxis stroke="#e2e8f0" />
            <Tooltip contentStyle={{ backgroundColor: '#1e2f4b', border: 'none' }} />
            <Line type="monotone" dataKey="value" stroke="#38e1ff" strokeWidth={2} />
          </LineChart>
        </ResponsiveContainer>
      </div>
    </div>
  );
};