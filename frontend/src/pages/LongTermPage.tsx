import { AnalyticsSection } from '../components/features/longTerm/AnalyticsSection';
import { BirdInfoSection } from '../components/features/longTerm/BirdInfoSection';
import { CctvSection } from '../components/features/longTerm/CctvSection';
import { HeatmapSection } from '../components/features/longTerm/HeatmapSection';
import { useTimeStore } from '../store/timeStore';

const LongTermPage = () => {
  const displayTime = useTimeStore((state) => state.displayTime);
  const month = displayTime
    ? displayTime.getMonth() + 1
    : new Date().getMonth() + 1;

  return (
    <div className="border-border-primary grid h-full min-h-0 w-full grid-cols-1 gap-4 p-4 lg:grid-cols-3">
      <div className="grid h-full min-h-0 grid-cols-1 gap-4 lg:col-span-2 lg:grid-cols-2">
        <div className="bg-bg-secondary border-border-primary h-full min-h-0 w-full rounded-lg border p-4 lg:col-span-2">
          <AnalyticsSection />
        </div>

        <div className="bg-bg-secondary border-border-primary h-full w-full rounded-lg border p-4">
          <HeatmapSection />
        </div>
        <div className="bg-bg-secondary border-border-primary min-h-0 rounded-lg border p-4">
          <CctvSection />
        </div>
      </div>

      <div className="bg-bg-secondary border-border-primary flex min-h-0 flex-col rounded-lg border p-4 lg:col-span-1">
        <BirdInfoSection month={month} />
      </div>
    </div>
  );
};

export default LongTermPage;
