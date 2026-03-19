import { useRadarCanvas } from '../../../hooks/useRadarCanvas';
import { useBirdStore } from '../../../store/radarStore';
import { useEffect } from 'react';
import { dummyBirds } from '../../../types/dummies';
import type { RadarBirdData } from '../../../types/radar';

const birds: RadarBirdData[] = dummyBirds;

export const RadarStatusPanel = () => {
  // useSSE('/');
  // const birds = useBirdStore((state) => state.birds);
  const canvasRef = useRadarCanvas(birds);
  const setBirds = useBirdStore((state) => state.setBirds);

  useEffect(() => {
    // 마운트 시점에 더미 데이터 세팅
    setBirds(birds);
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
