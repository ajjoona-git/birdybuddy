import type { CctvReportResponse } from "../../../types/cctv";
import { Title } from "../../common/Title"
import { CctvSectionReport } from "./CctvSectionReport";


const cctvReport: CctvReportResponse = {
    period: "DAY",
    report: [
      { cctvId: 1, ingestCount: 10, totalCount: 30 },
      { cctvId: 2, ingestCount: 1, totalCount: 45 },
      { cctvId: 3, ingestCount: 12, totalCount: 35 },
      { cctvId: 4, ingestCount: 5, totalCount: 20 },
    ],
  };


export const CctvSection = () => {

  return(
    <div className="flex flex-col gap-2">
      <Title title="CCTV 보고서" fontSize="text-xl" />
      <div className="grid grid-cols-2 p-2 gap-4">
        {
          cctvReport.report.map((item) => (
            <CctvSectionReport key={item.cctvId} cctvReport={item}></CctvSectionReport>
          ))
        }
      </div>
    </div>
  )
}