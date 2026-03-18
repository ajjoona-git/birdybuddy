import React from 'react';
import CloseIcon from '@mui/icons-material/Close';

/**
 * CctvMonitoringModal 컴포넌트의 Props 인터페이스 정의
 * 명시적인 타입 지정을 위해 Interface를 사용합니다.
 */
interface CctvModalProps {
  cctvId: number;
  onClose: () => void;
  videoElement?: React.ReactNode;
  //로그 데이터도 추가해야 함.
}

export function CctvStatusPanelModal({ cctvId, onClose }: CctvModalProps) {
  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40">
      {/* 모달 외피 */}
      <div className="flex aspect-3/2 h-[80vh] flex-col gap-2 bg-amber-300 px-6 py-4">
        <div className="flex h-11 w-full justify-between">
          <div className="self-end text-2xl">CCTV-{cctvId}</div>
          <button onClick={onClose} className="self-start">
            <CloseIcon />
          </button>
        </div>
        <div className="flex w-full flex-1 bg-orange-700">
          <div className="flex flex-1 items-center justify-center bg-indigo-700">
            <div className="aspect-video">이것은 비디오 영역</div>
          </div>
          <div className="w-1/3">이것은 로그 영역</div>
        </div>
      </div>
    </div>
  );
}
