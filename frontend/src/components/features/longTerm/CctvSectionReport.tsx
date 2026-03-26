import type { CctvReport } from '../../../types/cctv';

interface CctvReportProps {
  cctvReport: CctvReport;
}

export const CctvSectionReport = ({ cctvReport }: CctvReportProps) => {
  return (
    <div className="bg-bg-tertiary border-border-secondary flex h-full flex-1 flex-col justify-around gap-0 rounded-md border px-4 py-2">
      <span className="text-md text-text-secondary pr-8 font-bold">
        CCTV No.{cctvReport.cctvId}
      </span>
      <div>
        <span className="text-text-tertiary pr-4">
          포착 횟수: {cctvReport.ingestCount}회
        </span>
        <span className="text-text-tertiary">
          총 개체수: {cctvReport.totalCount}마리
        </span>
      </div>
      <div className="text-text-tertiary break-keep">
        관찰결과: 카메라 {cctvReport.direction}부에서 다수 탐지
      </div>
    </div>
  );
};
