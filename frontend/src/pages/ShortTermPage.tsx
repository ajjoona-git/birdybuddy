import { CctvStatus } from "../components/features/shortTerm/CctvStatus";
import { RadarStatus } from "../components/features/shortTerm/RadarStatus";

const ShortTermPage = () => {
  return (
    <div className="h-full w-full flex flex-col md:flex-row bg-fuchsia-600 p-4 gap-4">
      <div className="flex-1 p-2 bg-cyan-200">
        <CctvStatus />
      </div>
      <div className="flex-1 p-2 bg-cyan-200">
        <RadarStatus />
      </div>
    </div>
    
  )
}

export default ShortTermPage;