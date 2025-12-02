import "./GameInfo.css";
import PlayerTimer from "./PlayerTimer";

interface GameInfoProps {
  blackCaptures: number;
  whiteCaptures: number;
  currentPlayer: string;
  status: string;
  consecutivePasses: number;
  komi: number;
  boardSize: number;
  myColor: string | null;
  scoringSystem?: string;
  blackTimeMs?: number;
  whiteTimeMs?: number;
  blackTimeFormatted?: string;
  whiteTimeFormatted?: string;
  isBlackTimerActive?: boolean;
  isWhiteTimerActive?: boolean;
}

export default function GameInfo({
  blackCaptures,
  whiteCaptures,
  currentPlayer,
  status,
  consecutivePasses,
  komi,
  boardSize,
  myColor,
  scoringSystem,
  blackTimeMs,
  whiteTimeMs,
  blackTimeFormatted,
  whiteTimeFormatted,
  isBlackTimerActive,
  isWhiteTimerActive,
}: GameInfoProps) {
  const isGameOver = status !== "IN_PROGRESS" && status !== "SCORING";
  const isInScoringPhase = status === "SCORING";
  const isMyTurn = currentPlayer === myColor && !isGameOver && !isInScoringPhase;
  const showTimers = blackTimeFormatted !== undefined && whiteTimeFormatted !== undefined;

  const formatStatus = (s: string) => {
    if (s === "IN_PROGRESS") return `${currentPlayer}'s Turn`;
    if (s === "SCORING") return "Scoring Phase";
    return s.replace(/_/g, " ");
  };

  return (
    <div className="game-info">
      <h2>Go ({boardSize}×{boardSize})</h2>

      {showTimers && (
        <div className="info-section timers-section">
          <h3>⏱️ Time</h3>
          <div className="timers-container">
            <PlayerTimer
              color="BLACK"
              timeFormatted={blackTimeFormatted}
              isActive={isBlackTimerActive ?? false}
              timeMs={blackTimeMs ?? 0}
            />
            <PlayerTimer
              color="WHITE"
              timeFormatted={whiteTimeFormatted}
              isActive={isWhiteTimerActive ?? false}
              timeMs={whiteTimeMs ?? 0}
            />
          </div>
        </div>
      )}

      <div className="info-section">
        <h3>Current Turn</h3>
        <div className={`status ${isGameOver ? "finished" : isInScoringPhase ? "scoring" : "in-progress"}`}>
          {formatStatus(status)}
        </div>
        {isMyTurn && <div className="your-turn-indicator">⚡ Your Turn!</div>}
        {isInScoringPhase && <div className="scoring-indicator">📊 Mark dead stones</div>}
      </div>

      <div className="info-section">
        <h3>Captures</h3>
        <div className="captures">
          <div className="capture-row">
            <div className="stone-icon black" />
            <div className="capture-info">
              <span className="capture-label">Black</span>
              <span className="capture-count">{blackCaptures}</span>
            </div>
          </div>
          <div className="capture-row">
            <div className="stone-icon white" />
            <div className="capture-info">
              <span className="capture-label">White</span>
              <span className="capture-count">{whiteCaptures}</span>
            </div>
          </div>
        </div>
      </div>

      <div className="info-section">
        <h3>Game Details</h3>
        <div className="game-details">
          <div className="detail-row">
            <span className="detail-label">Komi</span>
            <span className="detail-value">{komi}</span>
          </div>
          <div className="detail-row">
            <span className="detail-label">Passes</span>
            <span className="detail-value">{consecutivePasses} / 2</span>
          </div>
          {scoringSystem && (
            <div className="detail-row">
              <span className="detail-label">Scoring</span>
              <span className="detail-value">
                {scoringSystem === 'CHINESE' ? '🇨🇳 Chinese' : '🇯🇵 Japanese'}
              </span>
            </div>
          )}
        </div>
        {myColor && (
          <div className="player-color">
            <div className={`stone-icon ${myColor.toLowerCase()}`} />
            <span className="player-color-text">You play as {myColor}</span>
          </div>
        )}
      </div>
    </div>
  );
}
