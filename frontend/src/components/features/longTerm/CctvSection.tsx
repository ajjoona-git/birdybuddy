import type { CctvReport } from '../../../types/cctv';
import { dummyCctvReport } from '../../../types/dummies';
import { mapReportToDirection } from '../../../utils/cctvReportUtils';
import { Title } from '../../common/Title';
import { CctvSectionReport } from './CctvSectionReport';

const cctvReport = mapReportToDirection(dummyCctvReport);

export const CctvSection = () => {
  return (
    <div className="flex h-full flex-col gap-2">
      <Title title="CCTV 보고서" fontSize="text-xl" />
      <div className="flex h-full flex-col gap-2 p-2">
        {cctvReport.map((item: CctvReport) => (
          <CctvSectionReport
            key={item.cctvId}
            cctvReport={item}
          ></CctvSectionReport>
        ))}
      </div>
    </div>
  );
};
