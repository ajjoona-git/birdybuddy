import { useTimeStore } from "../../../store/timeStore";
import type { CctvLogResponse } from "../../../types/cctv"
import { CctvStatusPanelModalLogsImage } from "./CctvStatusPanelModalLogsImage";
import { formatTime } from "../../../utils/timeUtils";

// 카드와 통합하는 방안 고려해 볼 것
interface CctvStatusPanelModalLogsProps {
    log: CctvLogResponse;
}
export const CctvStatusPanelModalLogs = ({ log }: CctvStatusPanelModalLogsProps) => {
    const { getDiffFromNow } = useTimeStore();
    const timediff = getDiffFromNow(new Date(log.ingestedAt));
    const formattedTime = formatTime(log.ingestedAt);
    
    return (
        <div className="flex w-full flex-col gap-2 p-2">
            <div className="bg-gray-600 border border-border-secondary ">
                <div className="w-full aspect-video">
                    <CctvStatusPanelModalLogsImage
                        s3Path={log.s3Path}
                        detections={log.detections}
                        frameWidth={log.frameWidth}
                        frameHeight={log.frameHeight}
                        />
                </div>
                <div className="flex flex-col gap-1">
                    cctv-{log.cameraId} | {log.ingestId} | {formattedTime} | {timediff}
                </div>
            </div>
            {/* 새로고침 버튼도 고려해봄직 하다 */}
        </div>
    )
}