import { useRadarSSE } from '../../../hooks/useRadarSSE';
import { useRadarCanvas } from '../../../hooks/useRadarCanvas';
import { useBirdStore } from '../../../store/useBirdStore';
import { useEffect } from 'react';

const dummyBirds = [
  { birdId: 1, x: 0.5, y: 0.5, z: 10 }, // 1사분면
  { birdId: 2, x: -0.3, y: 0.7, z: 5 }, // 2사분면
  { birdId: 3, x: -0.4, y: -0.4, z: 20 }, // 3사분면
  { birdId: 4, x: 0.2, y: -0.8, z: 15 }, // 4사분면
  { birdId: 5, x: 0, y: 0, z: 2 }, // 중심 근처
];

export const RadarStatusPanel = () => {
  // useRadarSSE('/');
  const canvasRef = useRadarCanvas();
  const setBirds = useBirdStore((state) => state.setBirds);

  useEffect(() => {
    // 마운트 시점에 더미 데이터 세팅
    setBirds(dummyBirds);
  }, [setBirds]);

  return (
    <div className="p-2 h-full relative">
      <img src="/maps/radarMap.png" className="w-full aspect-5/4" />
      <div className="absolute h-full w-full flex justify-center p-4">
        <canvas
          className="h-full aspect-square"
          ref={canvasRef}
          width={800}
          height={800}
          style={{ border: '2px solid #333', borderRadius: '50%' }}
        />
      </div>
    </div>
  );
};
