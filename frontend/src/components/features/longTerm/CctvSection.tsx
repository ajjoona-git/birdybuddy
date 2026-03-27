import { useCctvReport } from '../../../hooks/useCctvReport';
import type { CctvReport } from '../../../types/cctv';
// import { dummyCctvReport } from '../../../types/dummies';
// import { mapReportToDirection } from '../../../utils/cctvReportUtils';
import { Title } from '../../common/Title';
import { CctvSectionReport } from './CctvSectionReport';

// const CctvReports = mapReportToDirection(dummyCctvReport);

export const CctvSection = () => {
  const CctvReports = useCctvReport();

  return (
    <div className="flex h-full flex-col gap-2">
      <Title title="금주의 CCTV 통계" fontSize="text-xl" />
      <div className="flex h-full flex-col gap-2 p-2">
        {CctvReports.map((item: CctvReport) => (
          <CctvSectionReport
            key={item.cctvId}
            cctvReport={item}
          ></CctvSectionReport>
        ))}
      </div>
    </div>
  );
};
