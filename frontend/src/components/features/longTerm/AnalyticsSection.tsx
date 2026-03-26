// import { useState } from 'react';
import type { DropdownMenu } from '../../../types/dropdown';
import { Title } from '../../common/Title';
import { AnalyticsSectionGraph } from './AnalyticsSectionGraph';
// import { dummyGraph } from '../../../types/dummies';
import { useGraphData, type Granularity } from '../../../hooks/useGraphData';

const periods = [
  { id: 'YEAR', label: '전체' },
  { id: 'MONTH', label: '연간' },
  { id: 'DAY', label: '월간' },
  { id: 'HOUR', label: '일간' },
];

export const AnalyticsSection = () => {
  const { data, setGranularity } = useGraphData();
  const periodDropdown: DropdownMenu = {
    items: periods,
    onSelect: (item) => {
      console.log('선택된 기간 : ' + item.label);
      setGranularity(item.id as Granularity);
    },
    placeholder: '기간',
  };

  return (
    <div className="flex h-full min-h-0 w-full min-w-0 flex-col">
      <Title
        title="조류 데이터 동향"
        fontSize="text-xl"
        dropdowns={[periodDropdown]}
      />
      <div className="mt-2 min-h-50 w-full flex-1">
        <AnalyticsSectionGraph data={data} />
      </div>
    </div>
  );
};
