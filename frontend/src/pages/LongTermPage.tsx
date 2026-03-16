import { AnalyticsSection } from "../components/features/longTerm/AnalyticsSection";
import { BirdInfoSection } from "../components/features/longTerm/BirdInfoSection";
import { CctvSection } from "../components/features/longTerm/CctvSection";
import { HeatmapSection } from "../components/features/longTerm/HeatmapSection";

const LongTermPage = () => {
  return (
    <div className="grid lg:grid-cols-3 grid-cols-1 gap-4 h-full w-full p-4 bg-fuchsia-600">
      <div className="lg:col-span-2 grid md:grid-cols-2 grid-cols-1 h-full w-full gap-4 bg-cyan-200">
        <div className="md:col-span-2 p-4 h-full w-full bg-cyan-300">
          <AnalyticsSection />
        </div>

        <div className="p-4 h-full w-full bg-cyan-300">
          <HeatmapSection />
        </div>
        <div className="p-4 bg-cyan-300">
          <CctvSection />
        </div>
      </div>

    {/* 분리 필요 */}
      <div className="lg:col-span-1 p-4 bg-cyan-200">
        <BirdInfoSection month={2}/>
      </div>

    </div>
  )
}

export default LongTermPage;