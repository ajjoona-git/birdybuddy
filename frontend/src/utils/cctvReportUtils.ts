import type { CctvReport } from '../types/cctv';

type Direction = '좌측상단' | '우측상단' | '좌측하단' | '우측하단' | '중앙';

//왜 이런 애매한 숫자를 넣었냐하면 offset이 픽셀 단위인데 0이 아니면 중심을 벗어난 것으로 간주하는 작금의 현실이 부당하다고 느꼈습니다.
function getDirection(offsetX: number, offsetY: number): Direction {
  if (offsetX < 0 && offsetY < 0) return '좌측상단';
  if (offsetX > 0 && offsetY < 0) return '우측상단';
  if (offsetX < 0 && offsetY > 0) return '좌측하단';
  if (offsetX > 0 && offsetY > 0) return '우측하단';
  return '중앙';
}

export function mapReportToDirection(reports: CctvReport[]) {
  return reports.map((report) => {
    if (report.offsetX == null || report.offsetY == null) {
      console.warn(
        '[cctvReportUtils] offsetX/offsetY 누락 - cctvId:',
        report.cctvId,
        report,
      );
    }
    return {
      ...report,
      direction: getDirection(report.offsetX, report.offsetY), //필드값을 추가할 거야...
    };
  });
}
