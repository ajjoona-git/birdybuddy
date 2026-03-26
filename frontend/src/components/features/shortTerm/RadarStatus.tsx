import { Title } from '../../common/Title';
import { RadarStatusPanel } from './RadarStatusPanel';

export const RadarStatus = () => {
  return (
    <div className="flex flex-col gap-4 p-4">
      <Title title="레이더 실황판" fontSize="text-2xl" />
      <RadarStatusPanel />
    </div>
  );
};
