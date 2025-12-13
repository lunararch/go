import { useState, useEffect, useRef } from 'react';

export interface TimerState {
  blackTimeMs: number;
  whiteTimeMs: number;
  isBlackActive: boolean;
  isWhiteActive: boolean;
}

export interface UseGameTimerOptions {
  initialTimeMs: number;
  currentPlayer: 'BLACK' | 'WHITE' | 'EMPTY';
  isGameOver: boolean;
  isGameStarted: boolean;
  onTimeOut?: (player: 'BLACK' | 'WHITE') => void;
}

export function useGameTimer({
  initialTimeMs = 10 * 60 * 1000,
  currentPlayer,
  isGameOver,
  isGameStarted,
  onTimeOut,
}: UseGameTimerOptions) {
  const [blackTimeMs, setBlackTimeMs] = useState(initialTimeMs);
  const [whiteTimeMs, setWhiteTimeMs] = useState(initialTimeMs);
  const lastTickRef = useRef<number | null>(null);
  const intervalRef = useRef<ReturnType<typeof setInterval> | null>(null);
  const onTimeOutRef = useRef(onTimeOut);
  const initialTimeMsRef = useRef(initialTimeMs);

  useEffect(() => {
    onTimeOutRef.current = onTimeOut;
    initialTimeMsRef.current = initialTimeMs;
  }, [onTimeOut, initialTimeMs]);

  const formatTime = (ms: number): string => {
    const totalSeconds = Math.max(0, Math.floor(ms / 1000));
    const minutes = Math.floor(totalSeconds / 60);
    const seconds = totalSeconds % 60;
    return `${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`;
  };

  const resetTimers = (newTimeMs?: number) => {
    const time = newTimeMs ?? initialTimeMsRef.current;
    setBlackTimeMs(time);
    setWhiteTimeMs(time);
    lastTickRef.current = null;
  };

  useEffect(() => {
    if (intervalRef.current) {
      clearInterval(intervalRef.current);
      intervalRef.current = null;
    }

    if (isGameOver || !isGameStarted || currentPlayer === 'EMPTY') {
      lastTickRef.current = null;
      return;
    }

    lastTickRef.current = Date.now();

    intervalRef.current = setInterval(() => {
      const now = Date.now();
      const delta = now - (lastTickRef.current ?? now);
      lastTickRef.current = now;

      if (currentPlayer === 'BLACK') {
        setBlackTimeMs((prev) => {
          const newTime = Math.max(0, prev - delta);
          if (newTime === 0 && prev > 0) {
            onTimeOutRef.current?.('BLACK');
          }
          return newTime;
        });
      } else if (currentPlayer === 'WHITE') {
        setWhiteTimeMs((prev) => {
          const newTime = Math.max(0, prev - delta);
          if (newTime === 0 && prev > 0) {
            onTimeOutRef.current?.('WHITE');
          }
          return newTime;
        });
      }
    }, 100);

    return () => {
      if (intervalRef.current) {
        clearInterval(intervalRef.current);
        intervalRef.current = null;
      }
    };
  }, [currentPlayer, isGameOver, isGameStarted]);

  return {
    blackTimeMs,
    whiteTimeMs,
    blackTimeFormatted: formatTime(blackTimeMs),
    whiteTimeFormatted: formatTime(whiteTimeMs),
    isBlackActive: currentPlayer === 'BLACK' && !isGameOver && isGameStarted,
    isWhiteActive: currentPlayer === 'WHITE' && !isGameOver && isGameStarted,
    resetTimers,
    formatTime,
  };
}
