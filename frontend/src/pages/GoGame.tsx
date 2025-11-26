import { useParams } from "react-router-dom";
import { useKeycloak } from "../context/KeycloakContext";
import { useGoGame } from "../hooks/useGoGame";
import GoBoard from "../components/GoBoard";
import GameInfo from "../components/GameInfo";
import "./GoGame.css";

export default function GoGame() {
  const { gameId } = useParams<{ gameId: string }>();
  const { token, authenticated } = useKeycloak();

  const {
    board,
    currentPlayer,
    status,
    blackCaptures,
    whiteCaptures,
    consecutivePasses,
    boardSize,
    komi,
    isLoading,
    isError,
    isGameOver,
    isMyTurn,
    myColor,
    makeMove,
    pass,
    isMovePending,
    isPassPending,
  } = useGoGame(gameId!, token);

  const goBackToPlatform = () => {
    const platformUrl = import.meta.env.VITE_PLATFORM_URL || "http://localhost";
    const urlParams = new URLSearchParams(window.location.search);
    const tokenFromQuery = urlParams.get("token");
    const authToken = token || tokenFromQuery;

    try {
      const target = new URL(platformUrl);
      if (authToken) {
        target.searchParams.set("token", authToken);
      }
      window.location.href = target.toString();
    } catch (error) {
      console.error("Invalid platform URL configured, falling back:", error);
      if (authToken) {
        window.location.href = `${platformUrl}?token=${encodeURIComponent(authToken)}`;
      } else {
        window.location.href = platformUrl;
      }
    }
  };

  if (!authenticated) {
    return (
      <div className="go-game-container">
        <div className="loading">Please log in to play</div>
      </div>
    );
  }

  if (isLoading) {
    return (
      <div className="go-game-container">
        <div className="loading">Loading game...</div>
      </div>
    );
  }

  if (isError) {
    return (
      <div className="go-game-container">
        <div className="error">Error loading game. Please try again.</div>
        <button onClick={goBackToPlatform} className="back-button">
          Back to Platform
        </button>
      </div>
    );
  }

  const handleCellClick = (row: number, col: number) => {
    if (isMyTurn && !isMovePending) {
      makeMove(row, col);
    }
  };

  const handlePass = () => {
    if (isMyTurn && !isPassPending) {
      pass();
    }
  };

  return (
    <div className="go-game-container">
      <div className="game-header">
        <h1>Go Game</h1>
        <button onClick={goBackToPlatform} className="back-button">
          Back to Platform
        </button>
      </div>

      <div className="game-content">
        <div className="board-section">
          <GoBoard
            board={board}
            boardSize={boardSize}
            onCellClick={handleCellClick}
            disabled={!isMyTurn || isMovePending}
          />

          <div className="game-controls">
            <button
              onClick={handlePass}
              disabled={!isMyTurn || isPassPending || isGameOver}
              className="pass-button"
            >
              {isPassPending ? "Passing..." : "Pass"}
            </button>

            {isGameOver && (
              <div className="game-over-message">
                <h2>Game Over!</h2>
                <p>{status.replace("_", " ")}</p>
              </div>
            )}
          </div>
        </div>

        <div className="info-section-wrapper">
          <GameInfo
            blackCaptures={blackCaptures}
            whiteCaptures={whiteCaptures}
            currentPlayer={currentPlayer}
            status={status}
            consecutivePasses={consecutivePasses}
            komi={komi}
            boardSize={boardSize}
            myColor={myColor}
          />
        </div>
      </div>
    </div>
  );
}
