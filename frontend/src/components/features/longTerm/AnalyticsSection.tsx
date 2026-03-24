// import { useState } from 'react';
import type { DropdownMenu } from '../../../types/dropdown';
import { Title } from '../../common/Title';
import { AnalyticsSectionGraph } from './AnalyticsSectionGraph';
import { dummyGraph } from '../../../types/dummies';

const dummyData = dummyGraph;

const periods = [
  { id: 'YEAR', label: '전체' },
  { id: 'MONTH', label: '연간' },
  { id: 'DAY', label: '월간' },
  { id: 'HOUR', label: '일간' },
];

export const AnalyticsSection = () => {
  const periodDropdown: DropdownMenu = {
    items: periods,
    onSelect: (item) => {
      console.log('선택된 기간 : ' + item.label);
      // periodSelect(item.id);
    },
    placeholder: '기간',
  };

  return (
    <div className="flex h-full min-h-0 w-full min-w-0 flex-col">
      <Title
        title="조류 데이터 추이"
        fontSize="text-xl"
        dropdowns={[periodDropdown]}
      />
      <div className="mt-2 min-h-[200px] w-full flex-1">
        <AnalyticsSectionGraph data={dummyData} />
      </div>
    </div>
  );
};
