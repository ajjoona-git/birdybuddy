import { useEffect, useRef } from 'react';
import type { RadarBirdData } from '../types/radar';
import { getAltitudeColor } from '../utils/radarAltitudeUtils';

export function useRadarCanvas(birds: RadarBirdData[]) {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const birdsRef = useRef(birds);
  birdsRef.current = birds;
  const angleRef = useRef(0); // 레이더 회전 각도

  // 조류 데이터 그리기 함수
  const drawBirds = (
    ctx: CanvasRenderingContext2D,
    centerX: number,
    centerY: number,
    radius: number,
  ) => {
    birdsRef.current.forEach((bird) => {
      // -1~1변환 & 고도별 색 적용
      const posX = centerX + bird.x * radius;
      const posY = centerY + bird.y * radius;
      const color = getAltitudeColor(bird.z);

      ctx.beginPath();
      ctx.arc(posX, posY, 6, 0, Math.PI * 2);
      ctx.fillStyle = color;
      ctx.shadowBlur = 10;
      ctx.shadowColor = color;
      ctx.fill();
      ctx.shadowBlur = 0; // 다른 그리기에 영향 주지 않도록 초기화
    });
  };

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;

    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    const render = () => {
      const { width, height } = canvas;
      const centerX = width / 2;
      const centerY = height / 2;
      const radius = Math.min(centerX, centerY) * 1;

      // 1. 화면 초기화
      ctx.clearRect(0, 0, width, height);

      // 2. 레이더 배경 동심원
      ctx.strokeStyle = '#84CC16';
      ctx.lineWidth = 2;
      for (let i = 1; i <= 4; i++) {
        ctx.beginPath();
        ctx.arc(centerX, centerY, (radius / 4) * i, 0, Math.PI * 2);
        ctx.stroke();
      }

      // 3-1. 레이더 회전 효과
      angleRef.current = (angleRef.current + 0.03) % (Math.PI * 2);
      const gradient = ctx.createConicGradient(
        angleRef.current,
        centerX,
        centerY,
      );
      gradient.addColorStop(0, 'rgba(0, 255, 0, 0)');
      gradient.addColorStop(0.85, 'rgba(0, 255, 0, 0)');
      gradient.addColorStop(1, 'rgba(0, 255, 0, 0.9)');

      ctx.fillStyle = gradient;
      ctx.beginPath();
      ctx.moveTo(centerX, centerY);
      ctx.arc(
        centerX,
        centerY,
        radius,
        angleRef.current - 1.5,
        angleRef.current,
        false,
      );
      ctx.fill();

      // 3-2. 레이더 회전선
      ctx.strokeStyle = 'rgba(150, 255, 150, 1)';
      ctx.lineWidth = 2;
      ctx.beginPath();
      ctx.moveTo(centerX, centerY);
      ctx.lineTo(
        centerX + Math.cos(angleRef.current) * radius,
        centerY + Math.sin(angleRef.current) * radius,
      );
      ctx.stroke();

      // 4. 조류 데이터 그리기 (점)
      drawBirds(ctx, centerX, centerY, radius);

      requestAnimationFrame(render);
    };

    const animationId = requestAnimationFrame(render);
    return () => cancelAnimationFrame(animationId);
  }, []);

  return canvasRef;
}
