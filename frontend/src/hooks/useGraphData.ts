// useGraphData.ts
import { useState, useEffect, useCallback } from 'react';
import type { MergedGraphData, GraphResponse } from '../types/graph';
import { getCctvTrends } from '../api/cctvService';
import { getRadarTrends } from '../api/radarService';

export type Granularity = 'HOUR' | 'DAY' | 'MONTH' | 'YEAR';

interface UseGraphDataReturn {
  data: MergedGraphData[];
  isLoading: boolean;
  error: Error | null;
  granularity: Granularity;
  setGranularity: (granularity: Granularity) => void;
  refetch: () => void;
}

const mergeGraphData = (
  cctvResponse: GraphResponse | null,
  radarResponse: GraphResponse | null,
): MergedGraphData[] => {
  const mergeMap = new Map<string, MergedGraphData>();

  cctvResponse?.data.forEach(({ key, label, count }) => {
    mergeMap.set(key, { key, label, cctv: count });
  });

  radarResponse?.data.forEach(({ key, label, count }) => {
    const existing = mergeMap.get(key);
    if (existing) {
      existing.radar = count;
    } else {
      mergeMap.set(key, { key, label, radar: count });
    }
  });

  return Array.from(mergeMap.values()).sort((a, b) =>
    a.key.localeCompare(b.key),
  );
};

export const useGraphData = (): UseGraphDataReturn => {
  const [granularity, setGranularity] = useState<Granularity>('MONTH');
  const [data, setData] = useState<MergedGraphData[]>([]);
  const [isLoading, setIsLoading] = useState(false);
  const [error, setError] = useState<Error | null>(null);

  const fetchData = useCallback(async () => {
    setIsLoading(true);
    setError(null);

    console.log(`📈 [GraphData] ${granularity} 데이터 요청 시작`);

    try {
      const [cctvResult, radarResult] = await Promise.allSettled([
        getCctvTrends(granularity),
        getRadarTrends(granularity),
      ]);

      const cctvResponse =
        cctvResult.status === 'fulfilled' ? cctvResult.value : null;
      const radarResponse =
        radarResult.status === 'fulfilled' ? radarResult.value : null;

      // 개별 데이터 수신 로그
      if (cctvResponse)
        console.log('📈 [GraphData] CCTV 데이터 수신 성공:', cctvResponse);
      if (radarResponse)
        console.log('📈 [GraphData] Radar 데이터 수신 성공:', radarResponse);

      if (!cctvResponse && !radarResponse) {
        const cctvError =
          cctvResult.status === 'rejected' ? cctvResult.reason : null;
        const radarError =
          radarResult.status === 'rejected' ? radarResult.reason : null;

        console.error('📈 [GraphData] 모든 데이터 요청 실패:', {
          cctv: cctvError,
          radar: radarError,
        });

        setError(
          cctvError ?? radarError ?? new Error('데이터를 불러오지 못했습니다.'),
        );
        return;
      }

      setData(mergeGraphData(cctvResponse, radarResponse));
    } catch (err) {
      console.error('📈 [GraphData] 예상치 못한 오류:', err);
      setError(err instanceof Error ? err : new Error('알 수 없는 오류가 발생했습니다.'));
    } finally {
      setIsLoading(false);
    }
  }, [granularity]);

  useEffect(() => {
    fetchData();
  }, [fetchData]);

  return {
    data,
    isLoading,
    error,
    granularity,
    setGranularity,
    refetch: fetchData,
  };
};
