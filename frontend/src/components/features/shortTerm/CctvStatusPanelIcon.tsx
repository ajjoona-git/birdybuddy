import type { Cctv } from '../../../types/cctv';

// interface Cctv {
//   cctvId: number;
//   mapX: number;
//   mapY: number;
//   headingDeg: number;
//   fovDeg: number;
//   ingestCount: number;
//   totalCount: number;
// }

interface CctvIconProps {
  cctv: Cctv;
  onClick: () => void;
  isFlashing?: boolean;
}

export const CctvStatusPanelIcon = ({
  cctv,
  onClick,
  isFlashing = false,
}: CctvIconProps) => {
  const { cameraId, mapX, mapY, headingDeg, fovDeg, ingestCount, totalCount } =
    cctv;

  const fovStyle = {
    transform: `translate(-50%, -50%) rotate(${headingDeg}deg)`,
    background: `conic-gradient(
      from ${-fovDeg / 2}deg, 
      rgba(239, 68, 68, 0.2) 0deg ${fovDeg}deg, 
      transparent ${fovDeg}deg 360deg
    )`,
  };

  return (
    <div
      style={{
        left: `${mapX * 100}%`,
        top: `${mapY * 100}%`,
      }}
      className="absolute"
    >
      {/* CCTV 탐지 영역 */}
      <div
        style={fovStyle}
        className="pointer-events-none absolute size-40 rounded-full"
      />

      {/* CCTV 아이콘 */}
      <div
        onClick={onClick}
        className={`group absolute flex size-5 -translate-x-1/2 -translate-y-1/2 cursor-pointer items-center justify-center rounded-full bg-red-700 text-xs font-bold text-white ${
          isFlashing ? 'ring-opacity-60 animate-pulse ring-4 ring-red-400' : ''
        }`}
      >
        {cameraId}
        <div className="text-text-secondary bg-bg-primary absolute left-8 hidden rounded-md p-1 whitespace-nowrap group-hover:flex">
          탐지횟수: {ingestCount} / 총개체수: {totalCount}
        </div>
      </div>
    </div>
  );
};
