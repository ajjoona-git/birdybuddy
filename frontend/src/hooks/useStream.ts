import { useState, useEffect, useRef } from 'react';
import Hls from 'hls.js';

interface UseStreamProps {
  hlsUrl: string | null; // MediaMTX HLS 엔드포인트 (예: https://.../1/index.m3u8)
  videoRef: React.RefObject<HTMLVideoElement | null>;
}

export function useStream(props: UseStreamProps) {
  const [isLoading, setIsLoading] = useState<boolean>(false);
  const [error, setError] = useState<string | null>(null);
  const hlsRef = useRef<Hls | null>(null);

  function cleanup() {
    if (hlsRef.current) {
      hlsRef.current.destroy();
      hlsRef.current = null;
    }
  }

  useEffect(
    function () {
      if (!props.hlsUrl || !props.videoRef.current) return;

      setIsLoading(true);
      setError(null);

      const video = props.videoRef.current;

      if (Hls.isSupported()) {
        const hls = new Hls();
        hlsRef.current = hls;

        hls.loadSource(props.hlsUrl);
        hls.attachMedia(video);

        hls.on(Hls.Events.MANIFEST_PARSED, function () {
          setIsLoading(false);
          video.play().catch(() => {});
        });

        hls.on(Hls.Events.ERROR, function (_event, data) {
          if (data.fatal) {
            setError('영상 연결에 실패했습니다.');
            cleanup();
          }
        });
      } else if (video.canPlayType('application/vnd.apple.mpegurl')) {
        // Safari 네이티브 HLS
        video.src = props.hlsUrl;
        video.addEventListener('loadedmetadata', function () {
          setIsLoading(false);
          video.play().catch(() => {});
        });
      } else {
        setError('이 브라우저는 HLS를 지원하지 않습니다.');
        setIsLoading(false);
      }

      return function () {
        cleanup();
      };
    },
    [props.hlsUrl],
  );

  return {
    isLoading: isLoading,
    error: error,
  };
}
