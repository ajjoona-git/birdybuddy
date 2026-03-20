import type { CctvReport } from "../../../types/cctv";

interface CctvReportProps {
  cctvReport : CctvReport;
}

export const CctvSectionReport = ({cctvReport}: CctvReportProps) => {
  return (
    <div className="bg-bg-tertiary border rounded-md border-border-secondary px-4 py-2 h-auto">
      <span className="font-bold text-md text-text-secondary pr-8">CCTV No.{cctvReport.cctvId}</span>
      <span className="text-text-tertiary pr-4">포착 횟수: {cctvReport.ingestCount}회</span>
      <span className="text-text-tertiary">총 개체수: {cctvReport.totalCount}마리</span>
      <div className="text-text-tertiary break-keep">관찰결과: 카메라 {cctvReport.direction}부에서 많이 탐지됩니다.
      </div>
    </div>
  )
}