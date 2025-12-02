import {useParams} from "react-router-dom";
import {useKeycloak} from "../context/KeycloakContext";
import {useGoGame} from "../hooks/useGoGame";
import {useGoScore} from "../hooks/useGoScore";
import {useArcOverlay} from "../services/arc-overlay-sdk";
import {useGoAi} from "../hooks/useGoAi";
import GoBoard from "../components/GoBoard";
import GameInfo from "../components/GameInfo";
import "./GoGame.css";

export default function GoGame() {
    const {gameId} = useParams<{ gameId: string }>();
    const {token, authenticated, isAdmin} = useKeycloak();

    const {exitGame, isEmbedded} = useArcOverlay({
        gameId: 'go',
        gameName: 'Go',
        version: '1.0.0',
    });

    const {
        board,
        currentPlayer,
        status,
        blackCaptures,
        whiteCaptures,
        consecutivePasses,
        boardSize,
        komi,
        deadStones,
        blackPlayerConfirmed,
        whitePlayerConfirmed,
        bothPlayersReady,
        isLoading,
        isError,
        isGameOver,
        isInScoringPhase,
        isMyTurn,
        myColor,
        myId,
        gameDetails,
        makeMove,
        pass,
        resumeGame,
        toggleDeadStone,
        confirmDeadStones,
        resign,
        isMovePending,
        isPassPending,
        isResumePending,
        isToggleDeadStonePending,
        isConfirmDeadStonesPending,
        isResignPending,
    } = useGoGame(gameId!, token);

    const gameState = {
        gameId: gameId!,
        board,
        boardSize,
        currentPlayer: currentPlayer as "BLACK" | "WHITE" | "EMPTY",
        status: status as "IN_PROGRESS" | "WAITING" | "BLACK_WON" | "WHITE_WON" | "DRAW" | "RESIGNED" | "FINISHED" | "ABANDONED" | "SCORING",
        blackCaptures,
        whiteCaptures,
        komi,
        consecutivePasses,
        deadStones,
        blackPlayerConfirmed,
        whitePlayerConfirmed,
        bothPlayersReady,
    };

    const {
        isAiControlled,
        enableAiForOpponent,
        enableAiForAllPlayers,
        disableAiForAllPlayers,
        areAllPlayersAiControlled,
        isAiMoveInProgress,
    } = useGoAi({
        gameId: gameId!,
        gameState,
        currentUserId: myId,
        blackPlayerId: gameDetails?.blackPlayerId,
        whitePlayerId: gameDetails?.whitePlayerId,
        token,
    });

    const { score, isScoreLoading } = useGoScore(
        gameId!,
        token,
        isInScoringPhase || isGameOver
    );

    const goBackToPlatform = () => {
        if (isEmbedded) {
            exitGame('user_requested');
            return;
        }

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
        if (isInScoringPhase && !isToggleDeadStonePending) {
            toggleDeadStone(row, col);
        } else if (isMyTurn && !isMovePending && !isAiMoveInProgress) {
            makeMove(row, col);
        }
    };

    const handlePass = () => {
        if (isMyTurn && !isPassPending && !isAiMoveInProgress) {
            pass();
        }
    };

    const handleResign = () => {
        if (!isGameOver && !isResignPending) {
            if (window.confirm("Are you sure you want to resign? This will end the game and your opponent will win.")) {
                resign();
            }
        }
    };

    const handlePlayVsAi = () => {
        enableAiForOpponent();
    };

    const handleAiVsAi = () => {
        if (areAllPlayersAiControlled()) {
            disableAiForAllPlayers();
        } else {
            enableAiForAllPlayers();
        }
    };

    const isCurrentPlayerAi = isAiControlled(currentPlayer as "BLACK" | "WHITE");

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
                        disabled={isMovePending || isAiMoveInProgress || isCurrentPlayerAi || (isInScoringPhase && isToggleDeadStonePending)}
                        deadStones={deadStones}
                        blackTerritory={score?.blackTerritoryPositions}
                        whiteTerritory={score?.whiteTerritoryPositions}
                        neutralTerritory={score?.neutralPositions}
                        showTerritory={isInScoringPhase || isGameOver}
                    />

                    <div className="game-controls">
                        {isInScoringPhase ? (
                            <>
                                <div className="scoring-message">
                                    <h3>⚖️ Scoring Phase</h3>
                                    <p>Click on stones to mark them as dead.</p>
                                    <p>Once both players confirm, the game will be scored.</p>
                                    {blackPlayerConfirmed && <p className="confirmed">✓ Black confirmed</p>}
                                    {whitePlayerConfirmed && <p className="confirmed">✓ White confirmed</p>}
                                </div>
                                
                                {score && !isScoreLoading && (
                                    <div className="score-preview">
                                        <h4>📊 Score Preview (Chinese Rules)</h4>
                                        <div className="score-details">
                                            <div className="score-row">
                                                <span className="score-label">⚫ Black:</span>
                                                <span className="score-value">{score.blackScore}</span>
                                                <span className="score-breakdown">
                                                    ({score.blackStones} stones + {score.blackTerritory} territory)
                                                </span>
                                            </div>
                                            <div className="score-row">
                                                <span className="score-label">⚪ White:</span>
                                                <span className="score-value">{score.whiteScore}</span>
                                                <span className="score-breakdown">
                                                    ({score.whiteStones} stones + {score.whiteTerritory} territory + {score.komi} komi)
                                                </span>
                                            </div>
                                            <div className="score-winner">
                                                {score.winner !== "DRAW" 
                                                    ? `${score.winner === "BLACK" ? "⚫" : "⚪"} ${score.winner} leads by ${score.scoreDifference} points`
                                                    : "🤝 Game is tied"
                                                }
                                            </div>
                                        </div>
                                    </div>
                                )}

                                <div className="scoring-actions">
                                    <button
                                        onClick={confirmDeadStones}
                                        disabled={isConfirmDeadStonesPending}
                                        className="confirm-button"
                                    >
                                        {isConfirmDeadStonesPending ? "Confirming..." : "✓ Confirm Dead Stones"}
                                    </button>
                                    <button
                                        onClick={resumeGame}
                                        disabled={isResumePending}
                                        className="resume-button"
                                    >
                                        {isResumePending ? "Resuming..." : "🔄 Resume Game"}
                                    </button>
                                </div>
                                {bothPlayersReady && (
                                    <div className="both-ready-message">
                                        <p>✓ Both players ready! Scoring will be calculated soon...</p>
                                    </div>
                                )}
                            </>
                        ) : (
                            <>
                                <button
                                    onClick={handlePass}
                                    disabled={!isMyTurn || isPassPending || isGameOver || isAiMoveInProgress || isCurrentPlayerAi}
                                    className="pass-button"
                                >
                                    {isPassPending ? "Passing..." : "Pass"}
                                </button>
                                <button
                                    onClick={handleResign}
                                    disabled={isGameOver || isResignPending}
                                    className="resign-button"
                                >
                                    {isResignPending ? "Resigning..." : "🏳️ Resign"}
                                </button>
                            </>
                        )}

                        {!isGameOver && !isInScoringPhase && (
                            <div className="ai-controls">
                                <button
                                    onClick={handlePlayVsAi}
                                    className="ai-button"
                                    title="Enable AI to play as your opponent"
                                >
                                    🤖 Play vs AI
                                </button>

                                {isAdmin && (
                                    <button
                                        onClick={handleAiVsAi}
                                        className={`ai-button ${areAllPlayersAiControlled() ? "ai-active" : ""}`}
                                        title="Watch AI play against itself"
                                    >
                                        🤖 vs 🤖 {areAllPlayersAiControlled() ? "(Stop)" : "(Start)"}
                                    </button>
                                )}
                            </div>
                        )}

                        {isAiMoveInProgress && (
                            <div className="ai-thinking">
                                🤖 AI is thinking...
                            </div>
                        )}

                        {isGameOver && (
                            <div className="game-over-message">
                                <h2>🏆 Game Over!</h2>
                                <p className="game-result">{status.replace("_", " ")}</p>
                                
                                {score && (
                                    <div className="final-score">
                                        <h4>Final Score (Chinese Rules)</h4>
                                        <div className="score-details">
                                            <div className="score-row">
                                                <span className="score-label">⚫ Black:</span>
                                                <span className="score-value">{score.blackScore}</span>
                                            </div>
                                            <div className="score-row">
                                                <span className="score-label">⚪ White:</span>
                                                <span className="score-value">{score.whiteScore}</span>
                                            </div>
                                            <div className="score-difference">
                                                {score.winner !== "DRAW" 
                                                    ? `${score.winner === "BLACK" ? "⚫ Black" : "⚪ White"} wins by ${score.scoreDifference} points`
                                                    : "🤝 The game is a draw"
                                                }
                                            </div>
                                        </div>
                                    </div>
                                )}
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
