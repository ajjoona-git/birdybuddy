import type { RadarHeatmapData } from '../types/radar';

/**
 * 히트맵 원형 영역 필터링 유틸 함수 (Sparse Data 처리 포함)
 * 데이터의 공백을 채워 완전한 100x100 원형 레이더 바탕을 만듭니다.(원 내부=0, 원 외부=null)
 * 채워넣지 않으면 차트가 찌그러집니다.
 * 대신 렌더링 속도가 좀...
 */
export const circularHeatmap = (
  data: RadarHeatmapData[],
  centerX = 49,
  centerY = 49,
  radius = 50,
): RadarHeatmapData[] => {
  const dataMap = new Map<string, number>();
  if (data && data.length > 0) {
    data.forEach((d) => {
      dataMap.set(`${d.x},${d.y}`, d.count);
    });
  }

  // 100 x 100 전체 좌표계를 돌면서 데이터 생성 (ECharts 찌그러짐 방지)
  const fullHeatmapData: RadarHeatmapData[] = [];

  for (let y = 0; y < 100; y++) {
    for (let x = 0; x < 100; x++) {
      const dx = x - centerX;
      const dy = y - centerY;

      // 중심점 기준 거리가 radius보다 작으면 원의 내부
      if (Math.sqrt(dx * dx + dy * dy) < radius) {
        const count = dataMap.get(`${x},${y}`) || 0;
        fullHeatmapData.push({ x, y, count });
      } else {
        // 원 외부면 null처리
        fullHeatmapData.push({ x, y, count: null as unknown as number });
      }
    }
  }

  return fullHeatmapData;
};
