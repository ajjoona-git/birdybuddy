export interface APIResponse<T = any> {
  success: boolean; // 요청 성공 여부
  message: string; // 응답 관련 메시지
  data: T; // 실제 사용할 데이터 (데이터가 없을 경우 null)
}
