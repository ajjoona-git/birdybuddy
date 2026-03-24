import { useEffect, useState } from 'react';
import { CctvStatusPanelIcon } from './CctvStatusPanelIcon';
import { CctvStatusPanelModal } from './CctvStatusPanelModal';
import { dummyCctvList } from '../../../types/dummies';
import type { Cctv } from '../../../types/cctv';
import { useAlertStore } from '../../../store/alertStore';

const CctvList: Cctv[] = dummyCctvList;

export const CctvStatusPanel = () => {
  const [selectedId, setSelectedId] = useState<number | null>(null);
  const flashUntil = useAlertStore((state) => state.flashUntil);
  const stopFlash = useAlertStore((state) => state.stopFlash);
  const [now, setNow] = useState(Date.now());

  useEffect(() => {
    const interval = setInterval(() => {
      setNow(Date.now());
    }, 1000);
    return () => clearInterval(interval);
  }, []);

  const isFlashing = (cameraId: number) => {
    const end = flashUntil[cameraId];
    return !!end && now < end;
  };

  return (
    <div className="bg-bg-tertiary rounded-xl p-2">
      <div className="relative">
        <img
          src="/maps/cctvMap.png"
          className="aspect-5/4 rounded-lg"
          alt="CCTV-MAP"
        />

        {CctvList.map((cctv) => (
          <CctvStatusPanelIcon
            key={cctv.cctvId}
            cctv={cctv}
            isFlashing={isFlashing(cctv.cctvId)}
            onClick={() => {
              stopFlash(cctv.cctvId);
              setSelectedId(cctv.cctvId);
            }}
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
