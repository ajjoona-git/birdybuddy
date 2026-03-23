import React, { useEffect, useRef, useState } from 'react';
import CloseIcon from '@mui/icons-material/Close';
import { Title } from '../../common/Title';
//import { useCctvLogs } from '../../../hooks/useCctvLogs';
import { CctvStatusPanelModalLogs } from './CctvStatusPanelModalLogs';
import { dummyCctvLogs } from '../../../types/dummies';
import { getCctvStream } from '../../../api/cctvService';
import { useStream } from '../../../hooks/useStream';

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
  const streamTargetCctvId = 1;
  const [streamUrl, setStreamUrl] = useState<string | null>(null);
  const [streamInfoError, setStreamInfoError] = useState<string | null>(null);
  const videoRef = useRef<HTMLVideoElement | null>(null);
  const { stream, isLoading, error } = useStream({ streamUrl });

  useEffect(() => {
    let isMounted = true;

    setStreamUrl(null);
    setStreamInfoError(null);

    getCctvStream(streamTargetCctvId)
      .then((resp) => {
        if (!isMounted) return;
        setStreamUrl(resp.whepUrl);
      })
      .catch((err: unknown) => {
        if (!isMounted) return;
        const message =
          err instanceof Error
            ? err.message
            : 'CCTV stream info load failed.';
        setStreamInfoError(message);
      });

    return () => {
      isMounted = false;
    };
  }, [cctvId, streamTargetCctvId]);

  useEffect(() => {
    if (!videoRef.current) return;
    videoRef.current.srcObject = stream;

    return () => {
      if (videoRef.current) {
        videoRef.current.srcObject = null;
      }
    };
  }, [stream]);

  const playbackError = streamInfoError ?? error;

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
        <div className="flex w-full flex-1 gap-2 overflow-hidden">
          <div className="flex flex-1 flex-col bg-bg-tertiary rounded-sm py-2 px-4">
            <Title title="실시간 비디오" />
            <div className="flex flex-1 items-center justify-center">
              {playbackError ? (
                <div className="aspect-video flex items-center justify-center text-center text-sm text-white">
                  {playbackError}
                </div>
              ) : isLoading || streamUrl === null ? (
                <div className="aspect-video flex items-center justify-center text-white">
                  Loading stream...
                </div>
              ) : (
                <video
                  ref={videoRef}
                  autoPlay
                  playsInline
                  muted
                  className="aspect-video w-full rounded-sm bg-black object-contain"
                />
              )}
            </div>
          </div>
          {/* 로그 조회하는 영역 */}
          <div className="flex w-1/3 flex-col bg-bg-tertiary rounded-sm py-2 px-4 h-full min-h-0">
            <Title title="로그" />
            {/* 스크롤 바로 통제되는 영역 */}
            <div className="w-full overflow-auto">
              {/* 로그 카드 컴포넌트 설계 필요 */}
              {logs.map((log) => (
                <CctvStatusPanelModalLogs key={`${log.cameraId}-${log.ingestId}`} log={log} />
              ))}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
