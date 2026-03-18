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
}

export const CctvStatusPanelIcon = ({ cctv, onClick }: CctvIconProps) => {
  const { cctvId, mapX, mapY, headingDeg, fovDeg, ingestCount, totalCount } =
    cctv;

  const fovStyle = {
    transform: `translate(-50%, -50%) rotate(${headingDeg}deg)`,
    background: `conic-gradient(
      from ${-fovDeg / 2}deg, 
      rgba(239, 68, 68, 0.3) 0deg ${fovDeg}deg, 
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
      {/* CCTV 아이콘 */}
      <div
        onClick={onClick}
        className="absolute flex size-5 -translate-x-1/2 -translate-y-1/2 cursor-pointer items-center justify-center rounded-full bg-red-500 text-xs font-bold text-white"
      >
        {cctvId}
      </div>
      {/* CCTV 탐지 영역 */}
      <div
        style={fovStyle}
        className="pointer-events-none absolute size-35 rounded-full"
      />
    </div>
  );
};
