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
  const { data, setGranularity, isLoading, error, refetch } = useGraphData();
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
        {isLoading && (
          <div className="flex size-full items-center justify-center">
            <p className="text-text-secondary">데이터를 불러오는 중...</p>
          </div>
        )}
        {!isLoading && error && (
          <div className="flex size-full flex-col items-center justify-center gap-4">
            <p className="text-text-secondary">데이터를 불러오지 못했습니다.</p>
            <button
              onClick={refetch}
              className="bg-bg-tertiary border-border-secondary text-text-primary rounded-2xl rounded-md border px-4 py-1.5 text-sm hover:opacity-80"
            >
              다시 시도
            </button>
          </div>
        )}
        {!isLoading && !error && <AnalyticsSectionGraph data={data} />}
      </div>
    </div>
  );
};
