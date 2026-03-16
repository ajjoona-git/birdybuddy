import type { CctvReport } from "../../../types/cctv";

interface CctvReportProps {
  cctvReport : CctvReport;
}

export const CctvSectionReport = ({cctvReport}: CctvReportProps) => {
  return (
    <div className="bg-amber-300 p-4 h-auto">
      <div className="font-bold text-md">CCTV No.{cctvReport.cctvId}</div>
      <div>포착 횟수: {cctvReport.ingestCount}회</div>
      <div>총 개체수: {cctvReport.totalCount}마리</div>
    </div>
  )
}