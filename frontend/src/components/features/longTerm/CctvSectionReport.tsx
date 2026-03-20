import type { CctvReport } from "../../../types/cctv";

interface CctvReportProps {
  cctvReport : CctvReport;
}

export const CctvSectionReport = ({cctvReport}: CctvReportProps) => {
  return (
    <div className="bg-bg-tertiary border rounded-md border-border-secondary p-4 h-auto">
      <div className="font-bold text-md text-text-secondary">CCTV No.{cctvReport.cctvId}</div>
      <div className="text-text-tertiary">포착 횟수: {cctvReport.ingestCount}회</div>
      <div className="text-text-tertiary">총 개체수: {cctvReport.totalCount}마리</div>
    </div>
  )
}