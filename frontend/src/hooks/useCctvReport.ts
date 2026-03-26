import { useEffect, useState } from 'react';
import type { CctvReport } from '../types/cctv';
import { getCctvReport } from '../api/cctvService';
import { mapReportToDirection } from '../utils/cctvReportUtils';

export const useCctvReport = () => {
  const [cctvReport, setCctvReport] = useState<CctvReport[]>([]);

  useEffect(() => {
    console.log('[useCctvReport] CCTV 보고서 데이터 요청 시작');
    getCctvReport()
      .then((data) => {
        console.log('[useCctvReport] 응답 수신 - 항목 수:', data.length, data);
        const mapped = mapReportToDirection(data);
        console.log('[useCctvReport] 방향 변환 완료:', mapped);
        setCctvReport(mapped);
      })
      .catch((error) => {
        console.error('[useCctvReport] CCTV 보고서 데이터 요청 실패:', error);
      });
  }, []);

  return cctvReport;
};
