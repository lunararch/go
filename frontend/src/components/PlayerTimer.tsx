import './PlayerTimer.css';

interface PlayerTimerProps {
  color: 'BLACK' | 'WHITE';
  timeFormatted: string;
  isActive: boolean;
  timeMs: number;
}

export default function PlayerTimer({
  color,
  timeFormatted,
  isActive,
  timeMs,
}: PlayerTimerProps) {
  const isLowTime = timeMs < 60000;
  const isCriticalTime = timeMs < 30000;
  const isExpired = timeMs <= 0;

  return (
    <div
      className={`player-timer ${color.toLowerCase()} ${isActive ? 'active' : ''} ${
        isExpired ? 'expired' : isCriticalTime ? 'critical' : isLowTime ? 'low' : ''
      }`}
    >
      <div className="timer-stone">
        <div className={`stone-icon ${color.toLowerCase()}`} />
      </div>
      <div className="timer-content">
        <span className="timer-label">{color}</span>
        <span className="timer-time">{timeFormatted}</span>
      </div>
      {isActive && !isExpired && (
        <div className="timer-indicator">
          <span className="indicator-dot" />
        </div>
      )}
      {isExpired && <div className="timer-expired">TIME!</div>}
    </div>
  );
}
