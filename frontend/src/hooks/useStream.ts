import { useState, useEffect, useRef } from 'react';

interface UseStreamProps {
  streamUrl: string | null; // MediaMTX WHEP 엔드포인트 (예: http://.../stream/whep)
}

export function useStream(props: UseStreamProps) {
  const [stream, setStream] = useState<MediaStream | null>(null);
  const [isLoading, setIsLoading] = useState<boolean>(false);
  const [error, setError] = useState<string | null>(null);

  // WebRTC 연결 객체와 타이머를 담을 Ref (리렌더링 시에도 유지)
  const peerConnectionRef = useRef<RTCPeerConnection | null>(null);
  const reconnectTimeoutRef = useRef<number | null>(null);

  /**
   * WebRTC 연결을 초기화하고 서버와 SDP를 교환합니다.
   */
  async function connectStream() {
    if (props.streamUrl === null) {
      return;
    }

    try {
      setIsLoading(true);
      setError(null);

      // 1. PeerConnection 생성 (표준 설정)
      const pc = new RTCPeerConnection({
        iceServers: [{ urls: 'stun:stun.l.google.com:19302' }],
      });
      peerConnectionRef.current = pc;

      // 2. 미디어 트랙 수신 설정
      pc.addTransceiver('video', { direction: 'recvonly' });

      // 서버로부터 트랙을 받았을 때 실행할 핸들러
      pc.ontrack = function (event) {
        if (event.streams && event.streams[0]) {
          setStream(event.streams[0]);
          setIsLoading(false);
        }
      };

      // 3. SDP Offer 생성
      const offer = await pc.createOffer();
      await pc.setLocalDescription(offer);

      // 4. MediaMTX WHEP 엔드포인트로 POST 요청 (시그널링)
      const response = await fetch(props.streamUrl, {
        method: 'POST',
        body: offer.sdp,
        headers: {
          'Content-Type': 'application/sdp',
        },
      });

      if (response.ok === false) {
        throw new Error('WHEP 서버 응답에 실패했습니다.');
      }

      // 5. 서버로부터 받은 SDP Answer 설정
      const answerSdp = await response.text();
      await pc.setRemoteDescription({
        type: 'answer',
        sdp: answerSdp,
      });
    } catch (err) {
      console.error('WebRTC 연결 오류:', err);
      setError('영상 연결에 실패했습니다. 3초 후 재시도합니다.');

      // 재접속 로직 (3초 후 재실행)
      reconnectTimeoutRef.current = window.setTimeout(function () {
        connectStream();
      }, 3000);
    }
  }

  /**
   * 모든 연결과 스트림을 정지하는 정리 함수
   */
  function cleanup() {
    if (reconnectTimeoutRef.current) {
      window.clearTimeout(reconnectTimeoutRef.current);
    }

    if (peerConnectionRef.current) {
      peerConnectionRef.current.close();
      peerConnectionRef.current = null;
    }

    setStream(null);
  }

  // streamUrl이 변경되거나 모달이 열릴 때 실행
  useEffect(
    function () {
      if (props.streamUrl) {
        connectStream();
      }

      // 컴포넌트 언마운트(모달 닫힘) 시 Cleanup 실행
      return function () {
        cleanup();
      };
    },
    [props.streamUrl],
  );

  return {
    stream: stream,
    isLoading: isLoading,
    error: error,
  };
}
