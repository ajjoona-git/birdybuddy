import type { CctvLogResponse } from '../types/cctv';
import type { RadarBirdResponse } from '../types/radar';

const RETRY_BASE_DELAY_MS = 1000;
const MAX_RETRY_COUNT = 5;

export interface SseHandlers {
  onRadarUpdate: (data: RadarBirdResponse) => void;
  onCctvAlert: (data: CctvLogResponse) => void;
  onOpen?: () => void;
  onError?: (error: Event) => void;
}

export class SseService {
  private eventSource: EventSource | null = null;
  private endpoint: string;
  private retryCount = 0;
  private retryTimer: ReturnType<typeof setTimeout> | null = null;
  private handlers: SseHandlers | null = null;
  private manuallyClosed = false;

  constructor() {
    this.endpoint = `${import.meta.env.VITE_API_BASE_URL || ''}/api/short/sse`;
  }

  connect(handlers: SseHandlers): void {
    this.manuallyClosed = false;
    this.handlers = handlers;
    this._open();
  }

  private _open(): void {
    if (this.eventSource) {
      this.eventSource.close();
      this.eventSource = null;
    }

    console.log(
      `[SSE Service] 연결 시도 (시도 횟수: ${this.retryCount + 1})`,
      this.endpoint,
    );

    this.eventSource = new EventSource(this.endpoint);

    this.eventSource.onopen = () => {
      console.log('[SSE Service] 연결 성공');
      this.retryCount = 0; // 성공 시 재시도 카운트 초기화
      this.handlers?.onOpen?.();
    };

    this.eventSource.addEventListener('radar-update', (event) => {
      try {
        const data = JSON.parse(event.data);
        if (
          !data ||
          typeof data.radarId !== 'number' ||
          !Array.isArray(data.birds)
        ) {
          console.warn('[SSE] radar-update 데이터 형식 오류:', data);
          return;
        }
        this.handlers?.onRadarUpdate(data);
      } catch (e) {
        console.error('[SSE] radar-update 파싱 실패:', e);
      }
    });

    this.eventSource.addEventListener('cctv-alert', (event) => {
      try {
        const data = JSON.parse(event.data);
        if (!data || typeof data.cameraId !== 'number') {
          console.warn('[SSE] cctv-alert 데이터 형식 오류:', data);
          return;
        }
        this.handlers?.onCctvAlert(data);
      } catch (e) {
        console.error('[SSE] cctv-alert 파싱 실패:', e);
      }
    });

    this.eventSource.onerror = (error) => {
      console.error('[SSE Service] 연결 오류:', error);
      this.eventSource?.close();
      this.eventSource = null;
      this.handlers?.onError?.(error);
      this._scheduleRetry();
    };
  }

  private _scheduleRetry(): void {
    // 수동 종료이거나 최대 재시도 횟수 초과 시 중단
    if (this.manuallyClosed) return;

    if (this.retryCount >= MAX_RETRY_COUNT) {
      console.error(
        `[SSE Service] 최대 재시도 횟수(${MAX_RETRY_COUNT}회) 초과. 재연결 중단.`,
      );
      return;
    }

    // 기존 타이머가 있으면 제거
    if (this.retryTimer !== null) {
      clearTimeout(this.retryTimer);
      this.retryTimer = null;
    }

    const delay = RETRY_BASE_DELAY_MS * 2 ** this.retryCount; // 지수 백오프: 1s, 2s, 4s, 8s, 16s
    this.retryCount++;

    console.log(
      `[SSE Service] ${delay}ms 후 재연결 예정... (${this.retryCount}/${MAX_RETRY_COUNT})`,
    );

    this.retryTimer = setTimeout(() => {
      if (!this.manuallyClosed) {
        this._open();
      }
    }, delay);
  }

  disconnect(): void {
    this.manuallyClosed = true; // 재연결 루프 차단

    if (this.retryTimer !== null) {
      clearTimeout(this.retryTimer);
      this.retryTimer = null;
    }

    if (this.eventSource) {
      console.log('[SSE Service] 연결 종료:', this.endpoint);
      this.eventSource.close();
      this.eventSource = null;
    }

    this.retryCount = 0;
    this.handlers = null;
  }

  isConnected(): boolean {
    return this.eventSource?.readyState === EventSource.OPEN;
  }
}

// 싱글톤 인스턴스
export const sseService = new SseService();
