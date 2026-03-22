import type { DropdownMenu } from '../../../types/dropdown';
import { Title } from '../../common/Title';
import { HeatmapSectionArea } from './HeatmapSectionArea';
const altitudes = [
  { id: '1000', label: '1000' },
  { id: '3000', label: '3000' },
  { id: '5000', label: '5000' },
];

const periods = [
  { id: 'year', label: '연간' },
  { id: 'month', label: '월간' },
  { id: 'day', label: '일간' },
];

export const HeatmapSection = () => {
  const altitudeDropdown: DropdownMenu = {
    items: altitudes,
    onSelect: (item) => console.log('Selected altitude:', item),
    placeholder: '고도',
  };

  const periodDropdown: DropdownMenu = {
    items: periods,
    onSelect: (item) => console.log('Selected period:', item),
    placeholder: '기간',
  };

  return (
    <div className="flex h-full min-h-0 w-full flex-col gap-2">
      <Title
        title="히트맵"
        fontSize="text-xl"
        dropdowns={[altitudeDropdown, periodDropdown]}
      />
      <div className="flex h-full w-full items-center justify-center p-2">
        <div className="relative flex aspect-5/4 w-full items-center justify-center rounded-lg bg-[url(/maps/radarMap.png)] bg-cover">
          <HeatmapSectionArea />
        </div>
      </div>
    </div>
  );
};
