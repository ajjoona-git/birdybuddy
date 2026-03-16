import { Title } from "../../common/Title"
import { CctvStatusPanel } from "./CctvStatusPanel"


export const CctvStatus = () => {
  return (
    <div className="flex flex-col p-4 gap-4">
      <Title title="CCTV 실시간 조회" fontSize="text-2xl" />
      <CctvStatusPanel/>
    </div>
  )
}