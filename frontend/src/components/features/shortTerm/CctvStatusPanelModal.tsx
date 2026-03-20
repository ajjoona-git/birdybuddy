import React from 'react';
import CloseIcon from '@mui/icons-material/Close';
import { Title } from '../../common/Title';
//import { useCctvLogs } from '../../../hooks/useCctvLogs';
import { CctvStatusPanelModalLogs } from './CctvStatusPanelModalLogs';
import { dummyCctvLogs } from '../../../types/dummies';

// 이 모달 페이지에서 
interface CctvModalProps {
  cctvId: number;
  onClose: () => void;
  videoElement?: React.ReactNode;
  //로그 데이터도 추가해야 함.
}

const dummyLogs = dummyCctvLogs;
const logs = dummyLogs;

export function CctvStatusPanelModal({ cctvId, onClose }: CctvModalProps) {
  // 모달이 열리는 순간에 훅을 호출함.
  // const logs = useCctvLogs(cctvId);

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40">
      {/* 모달 외피 */}
      <div className="flex aspect-3/2 h-[80vh] flex-col gap-2 bg-bg-secondary rounded-md border border-border-primary px-6 py-4">
        <div className="flex h-11 w-full justify-between">
          <div className="self-end text-2xl text-white font-bold">CCTV-0{cctvId}</div>
          <button onClick={onClose} className="self-start cursor-pointer text-white">
            <CloseIcon />
          </button>
        </div>
        <div className="flex w-full flex-1 gap-2  overflow-hidden">
          <div className="flex flex-1 flex-col bg-bg-tertiary rounded-sm py-2 px-4">
            <Title title="실시간 비디오" />
            <div className="flex flex-1 items-center justify-center">
              <div className='aspect-video text-white'>
                나중에 비디오가 연결될 곳입니다. 가운데 정렬 안된상태임
              </div>
            </div>
          </div>
          {/* 로그 조회하는 영역 */}
          <div className="flex w-1/3 flex-col bg-bg-tertiary rounded-sm py-2 px-4 h-full min-h-0">
            <Title title="로그" />
            {/* 스크롤 바로 통제되는 영역 */}
            <div className='w-full overflow-auto'>
              {/* 로그 카드 컴포넌트 설계 필요 */}
              {logs.map((log) => (
                <CctvStatusPanelModalLogs log={log} />
              ))}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
