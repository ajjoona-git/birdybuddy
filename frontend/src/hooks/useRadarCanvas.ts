import { useEffect, useRef } from 'react';
import type { RadarBirdData } from '../types/radar';

export function useRadarCanvas(birds: RadarBirdData[]) {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const birdsRef = useRef(birds);
  birdsRef.current = birds;
  const angleRef = useRef(0); // 레이더 회전 각도

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;

    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    const render = () => {
      const { width, height } = canvas;
      const centerX = width / 2;
      const centerY = height / 2;
      const radius = Math.min(centerX, centerY) * 0.9;

      // 1. 화면 초기화
      ctx.clearRect(0, 0, width, height);

      // 2. 레이더 배경 동심원
      ctx.strokeStyle = '#00ff00';
      ctx.lineWidth = 1;
      for (let i = 1; i <= 4; i++) {
        ctx.beginPath();
        ctx.arc(centerX, centerY, (radius / 4) * i, 0, Math.PI * 2);
        ctx.stroke();
      }

      // 3-1. 레이더 회전 효과
      angleRef.current = (angleRef.current + 0.02) % (Math.PI * 2);
      const gradient = ctx.createConicGradient(
        angleRef.current,
        centerX,
        centerY,
      );
      gradient.addColorStop(0, 'rgba(0, 255, 0, 0)');
      gradient.addColorStop(0.9, 'rgba(0, 255, 0, 0)');
      gradient.addColorStop(1, 'rgba(0, 255, 0, 0.5)');

      ctx.fillStyle = gradient;
      ctx.beginPath();
      ctx.moveTo(centerX, centerY);
      ctx.arc(
        centerX,
        centerY,
        radius,
        angleRef.current - 0.5,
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
      birdsRef.current.forEach((bird) => {
        // -1~1 범위를 캔버스 좌표로 변환
        const posX = centerX + bird.x * radius;
        const posY = centerY + bird.y * radius;

        ctx.beginPath();
        ctx.arc(posX, posY, 4, 0, Math.PI * 2);
        ctx.fillStyle = '#ff0000'; // 탐지된 조류는 빨간색
        ctx.shadowBlur = 10;
        ctx.shadowColor = '#ff0000';
        ctx.fill();
        ctx.shadowBlur = 0; // 다른 그리기에 영향 주지 않도록 초기화
      });

      requestAnimationFrame(render);
    };

    const animationId = requestAnimationFrame(render);
    return () => cancelAnimationFrame(animationId);
  }, []);

  return canvasRef;
}
