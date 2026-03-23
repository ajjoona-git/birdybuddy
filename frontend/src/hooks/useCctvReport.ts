import { useEffect, useState } from 'react';
import type { CctvReport } from '../types/cctv';
import { getCctvReport } from '../api/cctvService';
import { mapReportToDirection } from '../utils/cctvReportUtils';

export const useCctvReport = () => {
  const [cctvReport, setCctvReport] = useState<CctvReport[]>([]);

  useEffect(() => {
    getCctvReport()
      .then((data) => setCctvReport(mapReportToDirection(data)))
      .catch(console.error);
  }, []);

  return cctvReport;
};
