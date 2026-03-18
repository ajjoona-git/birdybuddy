import { useState } from 'react';
import { CctvStatusPanelIcon } from './CctvStatusPanelIcon';
import { CctvStatusPanelModal } from './CctvStatusPanelModal';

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
    mapX: 0.22,
    mapY: 0.6,
    headingDeg: 330,
    fovDeg: 90,
    ingestCount: 5,
    totalCount: 45,
  },
  {
    cctvId: 2,
    mapX: 0.51,
    mapY: 0.25,
    headingDeg: 300,
    fovDeg: 90,
    ingestCount: 12,
    totalCount: 45,
  },
  {
    cctvId: 3,
    mapX: 0.55,
    mapY: 0.39,
    headingDeg: 160,
    fovDeg: 90,
    ingestCount: 8,
    totalCount: 45,
  },
  {
    cctvId: 4,
    mapX: 0.35,
    mapY: 0.63,
    headingDeg: 140,
    fovDeg: 90,
    ingestCount: 15,
    totalCount: 45,
  },
];

export const CctvStatusPanel = () => {
  const [selectedId, setSelectedId] = useState<number | null>(null);
  return (
    <div className="bg-emerald-500 p-2">
      <div className="relative">
        <img src="/maps/cctvMap.png" className="aspect-5/4" alt="CCTV-MAP" />

        {CctvList.map((cctv) => (
          <CctvStatusPanelIcon
            key={cctv.cctvId}
            cctv={cctv}
            onClick={() => setSelectedId(cctv.cctvId)}
          />
        ))}

        {selectedId !== null && (
          <CctvStatusPanelModal
            cctvId={selectedId}
            onClose={() => setSelectedId(null)} // 닫기 시 null로 초기화
          />
        )}
      </div>
    </div>
  );
};
