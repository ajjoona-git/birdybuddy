import ReactECharts from 'echarts-for-react';
import { useMemo } from 'react';
import { circularHeatmap } from '../../../utils/heatmapUtils';
import type { RadarHeatmapData } from '../../../types/radar';

interface HeatmapSectionAreaProps {
  heatmapData: RadarHeatmapData[];
}

// 더미데이터 보여주는 로직 혹시 몰라서 살려둠
// interface heatmapData {
//   x: number;
//   y: number;
//   count: number;
// }

// const chartData: heatmapData[] = [];
// for (let y = 0; y < 100; y++) {
//   for (let x = 0; x < 100; x++) {
//     chartData.push({
//       x,
//       y,
//       count: Math.floor(Math.random() * 100),
//     });
//   }
// }

// const centerX = 49;
// const centerY = 49;
// const radius = 50;

export const HeatmapSectionArea = ({
  heatmapData,
}: HeatmapSectionAreaProps) => {
  const { processedData, maxCount } = useMemo(() => {
    const processed = circularHeatmap(heatmapData);
    const max = Math.max(...heatmapData.map((d) => d.count), 1);
    return { processedData: processed, maxCount: max };
  }, [heatmapData]);

  const option = useMemo(
    () => ({
      animation: false,
      tooltip: {
        show: true,
        trigger: 'item',
        formatter: (params: any) => {
          const count = params.value ? params.value[2] : 0;
          return `
      탐지횟수: ${count}, x: ${params.value[0]}, y: ${params.value[1]}
    `;
        },
      },
      xAxis: { type: 'category', show: false, min: 0, max: 99 },
      yAxis: { type: 'category', show: false, min: 0, max: 99 },
      grid: { left: 0, right: 0, top: 0, bottom: 0, aspectRatio: 1 },
      visualMap: {
        show: false,
        min: 0,
        max: maxCount,
        inRange: {
          color: ['#ffffff', '#ffb6c1', '#ff69b4', '#ff1493', '#c71585'],
        },
      },
      series: [
        {
          type: 'heatmap',
          data: processedData.map((d) => [d.x, d.y, d.count]),
          emphasis: { disabled: true },
        },
      ],
    }),
    [processedData, maxCount],
  );

  return (
    <div className="absolute aspect-square h-[80%] p-2">
      <ReactECharts option={option} style={{ height: '100%', width: '100%' }} />
    </div>
  );
};
