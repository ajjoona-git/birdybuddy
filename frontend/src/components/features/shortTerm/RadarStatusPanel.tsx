import { useRadarCanvas } from '../../../hooks/useRadarCanvas';
import { useBirdStore } from '../../../store/useBirdStore';
import { useEffect } from 'react';

const dummyBirds = [
  { birdId: 1, x: 0.5, y: 0.5, z: 100 }, // 1사분면
  { birdId: 2, x: -0.3, y: 0.7, z: 5000 }, // 2사분면
  { birdId: 3, x: -0.4, y: -0.4, z: 202 }, // 3사분면
  { birdId: 4, x: 0.2, y: -0.8, z: 1547 }, // 4사분면
  { birdId: 5, x: 0, y: 0, z: 2984 }, // 중심 근처
  { birdId: 6, x: 0.8, y: 0.3, z: 1526 },
  { birdId: 7, x: 0.6, y: -0.2, z: 1338 },
  { birdId: 8, x: -0.7, y: 0.4, z: 786 },
  { birdId: 9, x: -0.9, y: -0.1, z: 4999 },
  { birdId: 10, x: 0.1, y: 0.9, z: 3060 },
  { birdId: 11, x: -0.2, y: -0.6, z: 3175 },
  { birdId: 12, x: 0.3, y: -0.4, z: 2214 },
  { birdId: 13, x: -0.5, y: 0.2, z: 83 },
  { birdId: 14, x: 0.9, y: -0.5, z: 3210 },
  { birdId: 15, x: -0.8, y: 0.8, z: 170 },
  { birdId: 16, x: 0.4, y: 0.1, z: 4465 },
  { birdId: 17, x: -0.1, y: 0.3, z: 1388 },
  { birdId: 18, x: 0.7, y: -0.7, z: 2116 },
  { birdId: 19, x: -0.6, y: -0.9, z: 4021 },
  { birdId: 20, x: 0.2, y: 0.6, z: 19 },
];

export const RadarStatusPanel = () => {
  // useSSE('/');
  const birds = useBirdStore((state) => state.birds);
  const canvasRef = useRadarCanvas(birds);
  const setBirds = useBirdStore((state) => state.setBirds);

  useEffect(() => {
    // 마운트 시점에 더미 데이터 세팅
    setBirds(dummyBirds);
  }, [setBirds]);

  return (
    <div className="p-2 h-full w-full bg-stone-400">
      <div className="relative h-full w-full flex justify-center items-center aspect-5/4 bg-[url(/maps/radarMap.png)] bg-cover">
        <canvas
          className="h-[80%] aspect-square absolute"
          ref={canvasRef}
          width={800}
          height={800}
          style={{ border: '2px solid #333', borderRadius: '50%' }}
        />
      </div>
    </div>
  );
};
