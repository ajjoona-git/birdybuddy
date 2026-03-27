import React, { useEffect, useRef, useState } from 'react';
import CloseIcon from '@mui/icons-material/Close';
import { Title } from '../../common/Title';
import { useCctvLogs } from '../../../hooks/useCctvLogs';
import { CctvStatusPanelModalLogs } from './CctvStatusPanelModalLogs';
// import { dummyCctvLogs } from '../../../types/dummies';
import { getCctvStream } from '../../../api/cctvService';
import { useStream } from '../../../hooks/useStream';

interface CctvModalProps {
  cctvId: number;
  onClose: () => void;
  videoElement?: React.ReactNode;
}

// const dummyLogs = dummyCctvLogs;

export function CctvStatusPanelModal({ cctvId, onClose }: CctvModalProps) {
  const logs = useCctvLogs(cctvId);
  const streamTargetCctvId = 1;
  const staticVideoMap: Record<number, string> = {
    2: '/video/video1.mp4',
    3: '/video/video2.mp4',
    4: '/video/video3.mp4',
  };
  const staticVideoSrc = staticVideoMap[cctvId] ?? null;
  const [hlsUrl, setHlsUrl] = useState<string | null>(null);
  const [streamInfoError, setStreamInfoError] = useState<string | null>(null);
  const videoRef = useRef<HTMLVideoElement | null>(null);
  const { isLoading, error } = useStream({ hlsUrl, videoRef });

  useEffect(() => {
    if (staticVideoSrc) return;

    let isMounted = true;

    setHlsUrl(null);
    setStreamInfoError(null);

    getCctvStream(streamTargetCctvId)
      .then((resp) => {
        if (!isMounted) return;
        // streamPath로 HLS URL 조합 (예: "1" → "/1/index.m3u8")
        const origin = window.location.origin;
        setHlsUrl(`${origin}/${resp.streamPath}/index.m3u8`);
      })
      .catch((err: unknown) => {
        if (!isMounted) return;
        const message =
          err instanceof Error ? err.message : 'CCTV stream info load failed.';
        setStreamInfoError(message);
      });

    return () => {
      isMounted = false;
    };
  }, [cctvId, staticVideoSrc, streamTargetCctvId]);

  const playbackError = streamInfoError ?? error;

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40">
      {/* 모달 외피 */}
      <div className="bg-bg-secondary border-border-primary flex aspect-3/2 h-[80vh] flex-col gap-2 rounded-md border px-6 py-4">
        <div className="flex h-11 w-full justify-between">
          <div className="self-end text-2xl font-bold text-white">
            CCTV-0{cctvId}
          </div>
          <button
            onClick={onClose}
            className="cursor-pointer self-start text-white"
          >
            <CloseIcon />
          </button>
        </div>
        <div className="flex w-full flex-1 gap-2 overflow-hidden">
          <div className="bg-bg-tertiary flex flex-1 flex-col rounded-sm px-4 py-2">
            <Title title="실시간 비디오" />
            <div className="flex flex-1 items-center justify-center">
              {playbackError && (
                <div className="flex aspect-video items-center justify-center text-center text-sm text-white">
                  {playbackError}
                </div>
              )}
              {!staticVideoSrc &&
                !playbackError &&
                (isLoading || hlsUrl === null) && (
                <div className="flex aspect-video items-center justify-center text-white">
                  Loading stream...
                </div>
              )}
              {staticVideoSrc ? (
                <video
                  src={staticVideoSrc}
                  autoPlay
                  loop
                  playsInline
                  muted
                  className="aspect-video w-full rounded-sm bg-black object-contain"
                />
              ) : (
                <video
                  ref={videoRef}
                  autoPlay
                  playsInline
                  muted
                  className={`aspect-video w-full rounded-sm bg-black object-contain ${playbackError || isLoading || hlsUrl === null ? 'hidden' : ''}`}
                />
              )}
            </div>
          </div>
          {/* 로그 조회하는 영역 */}
          <div className="bg-bg-tertiary flex h-full min-h-0 w-1/3 flex-col rounded-sm px-4 py-2">
            <Title title="로그" />
            <div className="w-full overflow-auto">
              {logs.map((log) => (
                <CctvStatusPanelModalLogs
                  key={`${log.cameraId}-${log.ingestId}`}
                  log={log}
                />
              ))}
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
