import { CctvStatus } from '../components/features/shortTerm/CctvStatus';
import { RadarStatus } from '../components/features/shortTerm/RadarStatus';

const ShortTermPage = () => {
  return (
    <div className="bg-bg-primary flex h-full w-full flex-col gap-4 p-4 lg:flex-row">
      <div className="border-border-primary bg-bg-secondary flex-1 rounded-lg border p-2">
        <CctvStatus />
      </div>
      <div className="border-border-primary bg-bg-secondary flex-1 rounded-lg border p-2">
        <RadarStatus />
      </div>
    </div>
  );
};

export default ShortTermPage;
