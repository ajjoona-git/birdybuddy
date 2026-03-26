import { useEffect, useState } from 'react';
import { CctvStatusPanelIcon } from './CctvStatusPanelIcon';
import { CctvStatusPanelModal } from './CctvStatusPanelModal';
import type { Cctv } from '../../../types/cctv';
import { useAlertStore } from '../../../store/alertStore';
import { useCctvMapStore } from '../../../store/cctvMapStore';

// const CctvList: Cctv[] = dummyCctvList;

export const CctvStatusPanel = () => {
  const [selectedId, setSelectedId] = useState<number | null>(null);
  const flashUntil = useAlertStore((state) => state.flashUntil);
  const stopFlash = useAlertStore((state) => state.stopFlash);
  const [now, setNow] = useState(Date.now());

  const cctvList = useCctvMapStore((state) => state.cctvList);
  const isInitialized = useCctvMapStore((state) => state.isInitialized);
  const fetchCctvMap = useCctvMapStore((state) => state.fetchCctvMap);

  // 첫 마운트 시 한 번만 API 호출
  useEffect(() => {
    if (!isInitialized) {
      fetchCctvMap();
    }
  }, [isInitialized, fetchCctvMap]);

  // 1초마다 현재 시간 업데이트 (깜빡임 체크용)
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

        {cctvList.map((cctv: Cctv) => (
          <CctvStatusPanelIcon
            key={cctv.cameraId}
            cctv={cctv}
            isFlashing={isFlashing(cctv.cameraId)}
            onClick={() => {
              stopFlash(cctv.cameraId);
              setSelectedId(cctv.cameraId);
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
