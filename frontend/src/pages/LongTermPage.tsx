import { AnalyticsSection } from "../components/features/longTerm/AnalyticsSection";
import { BirdInfoSection } from "../components/features/longTerm/BirdInfoSection";
import { CctvSection } from "../components/features/longTerm/CctvSection";
import { HeatmapSection } from "../components/features/longTerm/HeatmapSection";

const LongTermPage = () => {
  return (
    <div className="grid lg:grid-cols-3 grid-cols-1 gap-4 h-full w-full p-4 border-border-primary min-h-0">
      <div className="lg:col-span-2 grid md:grid-cols-2 grid-cols-1 gap-4 min-h-0">
        <div className="md:col-span-2 p-4 h-full w-full bg-bg-secondary border border-border-primary rounded-lg min-h-0">
          <AnalyticsSection />
        </div>

        <div className="p-4 h-full w-full bg-bg-secondary border border-border-primary rounded-lg min-h-0">
          <HeatmapSection />
        </div>
        <div className="p-4 bg-bg-secondary border border-border-primary rounded-lg min-h-0"> 
          <CctvSection />
        </div>
      </div>

      <div className="lg:col-span-1 p-4 bg-bg-secondary border border-border-primary rounded-lg min-h-0 flex flex-col">
        <BirdInfoSection month={2}/>
      </div>

    </div>
  )
}

export default LongTermPage;