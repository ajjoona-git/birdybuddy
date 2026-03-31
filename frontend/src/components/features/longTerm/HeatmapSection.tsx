import type { DropdownMenu } from '../../../types/dropdown';
import { useHeatmap } from '../../../hooks/useHeatmap';
import { Title } from '../../common/Title';
import { HeatmapSectionArea } from './HeatmapSectionArea';

const periods = [
  { id: 'YEAR', label: '연간' },
  { id: 'MONTH', label: '월간' },
  { id: 'DAY', label: '일간' },
];

const altitudes = [
  { id: '100', label: '100' },
  { id: '300', label: '300' },
  { id: '500', label: '500' },
  { id: '800', label: '800' },
  { id: '1000', label: '1000' },
];

export const HeatmapSection = () => {
  const { heatmapData, periodSelect, heightSelect } = useHeatmap();

  const periodDropdown: DropdownMenu = {
    items: periods,
    onSelect: (item) => {
      console.log('선택된 기간 : ' + item.label);
      periodSelect(item.id);
    },
    placeholder: '기간',
  };

  const altitudeDropdown: DropdownMenu = {
    items: altitudes,
    onSelect: (item) => {
      console.log('선택된 고도 : ' + item.label);
      heightSelect(item.id);
    },
    placeholder: '고도',
  };

  return (
    <div className="flex h-full min-h-0 w-full flex-col gap-2">
      <Title
        title="조류 이동 히트맵"
        fontSize="text-xl"
        dropdowns={[periodDropdown, altitudeDropdown]}
      />
      <div className="flex h-full w-full items-center justify-center p-2">
        <div className="relative flex aspect-5/4 w-full items-center justify-center rounded-lg bg-[url(/maps/radarMap.png)] bg-cover">
          <HeatmapSectionArea heatmapData={heatmapData} />
        </div>
      </div>
    </div>
  );
};
