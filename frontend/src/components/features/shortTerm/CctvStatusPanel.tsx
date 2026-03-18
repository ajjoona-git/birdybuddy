import { CctvStatusPanelIcon } from './CctvStatusPanelIcon';

interface Cctv {
  cctvId: number;
  mapX: number;
  mapY: number;
  headingDeg: number;
  fovDeg: number;
  ingestCount: number;
  totalCount: number;
}

const CctvList: Cctv[] = [
  {
    cctvId: 1,
    mapX: 0.15,
    mapY: 0.7,
    headingDeg: 0,
    fovDeg: 90,
    ingestCount: 5,
    totalCount: 45,
  },
  {
    cctvId: 2,
    mapX: 0.34,
    mapY: 0.43,
    headingDeg: 90,
    fovDeg: 90,
    ingestCount: 12,
    totalCount: 45,
  },
  {
    cctvId: 3,
    mapX: 0.5,
    mapY: 0.4,
    headingDeg: 180,
    fovDeg: 90,
    ingestCount: 8,
    totalCount: 45,
  },
  {
    cctvId: 4,
    mapX: 0.35,
    mapY: 0.6,
    headingDeg: 270,
    fovDeg: 90,
    ingestCount: 15,
    totalCount: 45,
  },
];

export const CctvStatusPanel = () => {
  return (
    <div className="p-2 bg-emerald-500">
      <div className="relative">
        <img src="/maps/cctvMap.png" className="aspect-5/4" alt="CCTV-MAP" />

        {CctvList.map((cctv) => (
          <CctvStatusPanelIcon key={cctv.cctvId} cctv={cctv} />
        ))}
      </div>
    </div>
  );
};
