import type { Detection } from '../../../types/cctv';

interface CctvStatusPanelModalLogsImageProps {
    s3Path: string;
    detections: Detection[];
    frameWidth: number;
    frameHeight: number;
}

const scaleDetectionBox = (
    detection: Detection,
    frameWidth: number,
    frameHeight: number,
) => ({
    left: `${(detection.bboxX / frameWidth) * 100}%`,
    top: `${(detection.bboxY / frameHeight) * 100}%`,
    width: `${(detection.bboxW / frameWidth) * 100}%`,
    height: `${(detection.bboxH / frameHeight) * 100}%`,
});

export const CctvStatusPanelModalLogsImage = ({
    s3Path,
    detections,
    frameWidth,
    frameHeight,
}: CctvStatusPanelModalLogsImageProps) => {
    return (
        <div className="relative w-full">
            <img
                src={s3Path}
                alt="detection"
                className="block w-full"
            />
            {detections?.map((detection) => {
                const boxStyle = scaleDetectionBox(detection, frameWidth, frameHeight);
                return (
                    <div
                        key={detection.detectionId}
                        style={boxStyle}
                        className="absolute border-2 border-red-400"
                    />
                );
            })}
        </div>
    );
};
