import { CctvStatus } from "../components/features/shortTerm/CctvStatus";
import { RadarStatus } from "../components/features/shortTerm/RadarStatus";

const ShortTermPage = () => {
  return (
    <div className="h-full w-full flex flex-col md:flex-row p-4 gap-4 bg-bg-primary">
      <div className="flex-1 p-2 border rounded-lg border-border-primary bg-bg-secondary">
        <CctvStatus />
      </div>
      <div className="flex-1 p-2 border rounded-lg border-border-primary bg-bg-secondary">
        <RadarStatus />
      </div>
    </div>
    
  )
}

export default ShortTermPage;