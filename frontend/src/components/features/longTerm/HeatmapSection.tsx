import { Title } from "../../common/Title"
import { HeatmapSectionArea } from "./HeatmapSectionArea"

export const HeatmapSection = () => {
  return (
    <div className="flex flex-col gap-2 h-full w-full">
          <Title title="히트맵" fontSize="text-xl" />
          <div className="p-4 w-full flex justify-center items-center bg-[url(/maps/radarMap.png)] aspect-5/4 bg-cover">
            <HeatmapSectionArea />
          </div>
        </div>
  )
}