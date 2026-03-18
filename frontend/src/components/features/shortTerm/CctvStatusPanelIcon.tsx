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
}

export const CctvStatusPanelIcon = ({ cctv }: CctvIconProps) => {
  return (
    <div
      style={{
        left: `${cctv.mapX * 100}%`,
        top: `${cctv.mapY * 100}%`,
      }}
      className="absolute size-5 bg-red-500 rounded-full -translate-x-1/2 -translate-y-1/2 flex justify-center items-center text-white text-xs font-bold"
    >
      {cctv.cctvId}
    </div>
  );
};
