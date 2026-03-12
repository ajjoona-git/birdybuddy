import ReactECharts from 'echarts-for-react';
interface heatmapData {
  x: number;
  y: number;
  count: number;
}

const chartData: heatmapData[] = [];
for (let y = 0; y < 100; y++) {
  for (let x = 0; x < 100; x++) {
    chartData.push({
      x,
      y,
      count: Math.floor(Math.random() * 100),
    });
  }
}

const centerX = 49;
const centerY = 49;
const radius = 50;

// 데이터를 매핑할 때 원형 영역 내부인지 확인
// const filteredData = chartData
//   .filter(d => {
//     const dx = d.x - centerX;
//     const dy = d.y - centerY;
//     return Math.sqrt(dx * dx + dy * dy) < radius;
//   })
//   .map(d => [d.x, d.y, d.count]);

export const HeatmapSectionArea = () => {
  // 2. 히트맵 설정 옵션
  const option = {
    tooltip: { show: true, trigger: 'item', formatter: (params: any) => {
    const [x, y, value] = params.value;

    return `
      x: ${x}<br/>
      y: ${y}<br/>
      count: ${value}
    `;
  } },
    xAxis: { type: 'category', show: false, min: 0, max: 99 },
    yAxis: { type: 'category', show: false, min: 0, max: 99 },
    grid: { left: 0, right: 0, top: 0, bottom: 0, aspectRatio: 1 },
    visualMap: {
      show: false,
      min: 0,
      max: 350,
      inRange: {color: ['#0000ff', '#4682b4', '#ffff00', '#ff8c00', '#ff0000']}
    },
    series: [{
      type: 'heatmap',
      data: chartData.map(d => [d.x, d.y, d.count]),
      emphasis: { disabled: true}
    }]
  };


  return (
      <div className="aspect-square h-full">
      <ReactECharts option={option} 
      style={{height:'100%', width:'100%'}}
      className="h-full aspect-square"
      />
      </div>
    
  );
}