import { useRadarCanvas } from '../../../hooks/useRadarCanvas';
import { useBirdStore } from '../../../store/radarStore';
import { useEffect } from 'react';
import { dummyBirds } from '../../../types/dummies';
import type { RadarBirdData } from '../../../types/radar';
import { ALTITUDE_RANGES } from '../../../utils/radarAltitudeUtils';

const birds: RadarBirdData[] = dummyBirds;

export const RadarStatusPanel = () => {
  // useSSE('/');
  // const birds = useBirdStore((state) => state.birds);
  const canvasRef = useRadarCanvas(birds);
  const setBirds = useBirdStore((state) => state.setBirds);
  const legend = ALTITUDE_RANGES;

  useEffect(() => {
    // 마운트 시점에 더미 데이터 세팅
    setBirds(birds);
  }, [setBirds]);

  return (
    <div className="p-2 h-full w-full bg-bg-tertiary rounded-xl">
      <div className="relative h-full w-full flex justify-center items-center aspect-5/4 bg-[url(/maps/radarMap.png)] bg-cover rounded-lg">
        <canvas
          className="h-[80%] aspect-square absolute border-2 border-lime-500 rounded-full bg-lime-400/20"
          ref={canvasRef}
          width={800}
          height={800}
        />
        <div className='absolute flex flex-col gap-1 bottom-5 left-5 bg-white/50 rounded-md p-2'>
          {legend.map((item) => (
            <div key={item.max} className="flex items-center gap-1 text-xs text-gray-700">
              <div className="size-2 rounded-full" style={{ backgroundColor: item.color }} />
              <span>{item.label}</span>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
};
