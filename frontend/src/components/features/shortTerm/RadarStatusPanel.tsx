import { useRadarCanvas } from '../../../hooks/useRadarCanvas';
import { useBirdStore } from '../../../store/radarStore';
import { ALTITUDE_RANGES } from '../../../utils/radarAltitudeUtils';

export const RadarStatusPanel = () => {
  const birds = useBirdStore((state) => state.birds);
  const canvasRef = useRadarCanvas(birds);
  const legend = ALTITUDE_RANGES;

  return (
    <div className="bg-bg-tertiary h-full w-full rounded-xl p-2">
      <div className="relative flex aspect-5/4 h-full w-full items-center justify-center rounded-lg bg-[url(/maps/radarMap.png)] bg-cover">
        <canvas
          className="absolute aspect-square h-[80%] rounded-full border-2 border-lime-500 bg-lime-400/20"
          ref={canvasRef}
          width={800}
          height={800}
        />
        <div className="absolute bottom-5 left-5 flex flex-col gap-1 rounded-md bg-white/50 p-2">
          {legend.map((item) => (
            <div
              key={item.max}
              className="flex items-center gap-1 text-xs text-gray-700"
            >
              <div
                className="size-2 rounded-full"
                style={{ backgroundColor: item.color }}
              />
              <span>{item.label}</span>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
};
