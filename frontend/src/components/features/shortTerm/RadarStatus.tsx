import { Title } from "../../common/Title"
import { RadarStatusPanel } from "./RadarStatusPanel"


export const RadarStatus = () => {
  return (
    <div className="flex flex-col p-4 gap-4">
      <Title title="레이더 실시간 조회" fontSize="text-2xl" />
      <RadarStatusPanel/>
    </div>
  )
}