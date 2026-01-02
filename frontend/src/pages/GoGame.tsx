import {useEffect, useState} from "react";
import {useNavigate, useParams} from "react-router-dom";
import {
    Alert,
    AppBar,
    Box,
    Button,
    Chip,
    CircularProgress,
    Container,
    IconButton,
    Paper,
    Stack,
    Toolbar,
    Typography,
} from "@mui/material";
import {ArrowBack} from "@mui/icons-material";
import {useKeycloak} from "../context/KeycloakContext";
import {useGoGame} from "../hooks/useGoGame";
import {useGoScore} from "../hooks/useGoScore";
import {useArcOverlay} from "../services/arc-overlay-sdk";
import {useGoAi} from "../hooks/useGoAi";
import {useGameTimer} from "../hooks/useGameTimer";
import GoBoard from "../components/GoBoard";
import GameInfo from "../components/GameInfo";
import GameSettingsScreen from "../components/GameSettingsScreen";
import {ThemeSwitcher} from "../components/ThemeSwitcher";
import type {GameSettings} from "../types";
import {DEFAULT_GAME_SETTINGS} from "../types";

const isStandaloneMode = (): boolean => {
    const urlParams = new URLSearchParams(window.location.search);
    return urlParams.get('standalone') === 'true';
};

export default function GoGame() {
    const {gameId} = useParams<{ gameId: string }>();
    const navigate = useNavigate();
    const {token, isAdmin, isStandaloneMode: contextStandalone} = useKeycloak();
    const [showCoordinates, setShowCoordinates] = useState(true);
    
    const standalone = isStandaloneMode() || contextStandalone;

    const {exitGame, isEmbedded, endGame} = useArcOverlay({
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
        gameExists,
        attemptedCreate,
        isGameOver,
        isInScoringPhase,
        isMyTurn,
        myColor,
        myId,
        gameDetails,
        createGame: createGameFromHook,
        isCreateGamePending,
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
    } = useGoGame(gameId!);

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
    });

    const { score, isScoreLoading } = useGoScore(
        gameId!,
        isInScoringPhase || isGameOver
    );

    const urlParams = new URLSearchParams(window.location.search);
    const participantsParam = urlParams.get('participants');
    const participants = participantsParam ? participantsParam.split(',').filter(p => p.trim() !== '') : [];
    const isHost = standalone || participants.length === 0 || participants[0] === myId || myId === participants[0];

    const [showSettings, setShowSettings] = useState(isHost);
    const [gameSettings, setGameSettings] = useState<GameSettings>(() => {
        if (standalone) {
            const storedBoardSize = sessionStorage.getItem('standalone_board_size');
            if (storedBoardSize) {
                return {
                    ...DEFAULT_GAME_SETTINGS,
                    boardSize: parseInt(storedBoardSize, 10) as 9 | 13 | 19,
                };
            }
        }
        return DEFAULT_GAME_SETTINGS;
    });
    const [settingsSynced, setSettingsSynced] = useState(false);

    const shouldShowSettings = showSettings && !gameExists && !attemptedCreate && isHost;

    const handleTimeOut = (player: 'BLACK' | 'WHITE') => {
        console.log(`${player} ran out of time!`);
    };

    const {
        blackTimeMs,
        whiteTimeMs,
        blackTimeFormatted,
        whiteTimeFormatted,
        isBlackActive,
        isWhiteActive,
        resetTimers,
    } = useGameTimer({
        initialTimeMs: gameSettings.timeControlMinutes * 60 * 1000,
        currentPlayer: currentPlayer as 'BLACK' | 'WHITE' | 'EMPTY',
        isGameOver,
        isGameStarted: !shouldShowSettings && status === 'IN_PROGRESS',
        onTimeOut: handleTimeOut,
    });

    useEffect(() => {
        if (gameExists && gameDetails && !settingsSynced) {
            const syncedSettings: GameSettings = {
                boardSize: (gameDetails.boardSize as 9 | 13 | 19) || DEFAULT_GAME_SETTINGS.boardSize,
                komi: gameDetails.komi || DEFAULT_GAME_SETTINGS.komi,
                scoringSystem: DEFAULT_GAME_SETTINGS.scoringSystem,
                timeControlMinutes: gameDetails.timeControlMinutes || DEFAULT_GAME_SETTINGS.timeControlMinutes,
                handicap: DEFAULT_GAME_SETTINGS.handicap,
            };
            console.log('Syncing game settings from backend:', syncedSettings);
            setGameSettings(syncedSettings);
            setSettingsSynced(true);
            setShowSettings(false);

            resetTimers(syncedSettings.timeControlMinutes * 60 * 1000);
        }
    }, [gameExists, gameDetails, settingsSynced, resetTimers]);

    useEffect(() => {
        if (isGameOver && gameDetails && score) {
            const isDraw = score.winner === 'DRAW';
            let winnerId: string | undefined;
            let loserId: string | undefined;

            if (!isDraw) {
                if (score.winner === 'BLACK') {
                    winnerId = gameDetails.blackPlayerId;
                    loserId = gameDetails.whitePlayerId;
                } else if (score.winner === 'WHITE') {
                    winnerId = gameDetails.whitePlayerId;
                    loserId = gameDetails.blackPlayerId;
                }
            }

            endGame({
                winnerId,
                loserId,
                isDraw,
                finalScores: score ? {
                    BLACK: score.blackScore,
                    WHITE: score.whiteScore
                } : undefined
            });
        }
    }, [isGameOver, gameDetails, score, endGame]);

    const handleStartGame = (settings: GameSettings) => {
        setGameSettings(settings);
        createGameFromHook({
            boardSize: settings.boardSize,
            komi: settings.komi,
            timeControlMinutes: settings.timeControlMinutes,
        });
        setShowSettings(false);
        resetTimers(settings.timeControlMinutes * 60 * 1000);
        console.log('Starting game with settings:', settings);
    };

    const goBackToPlatform = () => {
        if (standalone) {
            navigate('/');
            return;
        }

        if (isEmbedded) {
            exitGame('user_requested');
            return;
        }

        const platformUrl = import.meta.env.VITE_PLATFORM_URL || "http://localhost";
        const urlParamsNav = new URLSearchParams(window.location.search);
        const tokenFromQuery = urlParamsNav.get("token");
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

    if (shouldShowSettings) {
        return (
            <GameSettingsScreen
                isHost={isHost}
                isLoading={isCreateGamePending}
                onStartGame={handleStartGame}
                onCancel={goBackToPlatform}
            />
        );
    }

    if (isLoading || (!gameExists && !isHost) || (!gameExists && attemptedCreate)) {
        return (
            <Container maxWidth="md">
                <Box
                    sx={{
                        display: 'flex',
                        flexDirection: 'column',
                        alignItems: 'center',
                        justifyContent: 'center',
                        minHeight: '100vh',
                        gap: 2,
                    }}
                >
                    <CircularProgress size={60}/>
                    <Typography variant="h6" color="text.secondary">
                        {!gameExists && !isHost ? "Waiting for host to start game..." : "Loading game..."}
                    </Typography>
                </Box>
            </Container>
        );
    }

    if (isError) {
        return (
            <Container maxWidth="md">
                <Box
                    sx={{
                        display: 'flex',
                        flexDirection: 'column',
                        alignItems: 'center',
                        justifyContent: 'center',
                        minHeight: '100vh',
                        gap: 3,
                    }}
                >
                    <Alert severity="error" sx={{width: '100%'}}>
                        Error loading game. Please try again.
                    </Alert>
                    <Button
                        variant="contained"
                        onClick={goBackToPlatform}
                        startIcon={<ArrowBack/>}
                    >
                        Back to Platform
                    </Button>
                </Box>
            </Container>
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
        <Box sx={{flexGrow: 1, bgcolor: 'background.default', minHeight: '100vh'}}>
            <AppBar position="static" color="default" elevation={1}>
                <Toolbar>
                    <IconButton
                        edge="start"
                        color="inherit"
                        onClick={goBackToPlatform}
                        sx={{mr: 2}}
                    >
                        <ArrowBack/>
                    </IconButton>
                    <Typography variant="h6" component="div" sx={{flexGrow: 1}}>
                        Go Game
                    </Typography>
                    <ThemeSwitcher/>
                </Toolbar>
            </AppBar>

            <Container maxWidth="xl" sx={{mt: 3, mb: 3}}>
                <Stack direction={{xs: 'column', lg: 'row'}} spacing={3}>
                    <Box sx={{flex: '1 1 65%'}}>
                        <Paper elevation={2} sx={{p: 3}}>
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
                                showCoordinates={showCoordinates}
                            />

                            <Box sx={{mt: 2, display: 'flex', justifyContent: 'center'}}>
                                <Button
                                    variant="outlined"
                                    size="small"
                                    onClick={() => setShowCoordinates(!showCoordinates)}
                                >
                                    {showCoordinates ? 'Hide Coordinates' : 'Show Coordinates'}
                                </Button>
                            </Box>

                            <Box sx={{mt: 3}}>
                                {isInScoringPhase ? (
                                    <Stack spacing={2}>
                                        <Paper elevation={0}
                                               sx={{p: 2, bgcolor: 'info.light', color: 'info.contrastText'}}>
                                            <Typography variant="h6" gutterBottom>
                                                ⚖️ Scoring Phase
                                            </Typography>
                                            <Typography variant="body2">
                                                Click on stones to mark them as dead.
                                            </Typography>
                                            <Typography variant="body2">
                                                Once both players confirm, the game will be scored.
                                            </Typography>
                                            <Stack direction="row" spacing={1} sx={{mt: 1}}>
                                                {blackPlayerConfirmed &&
                                                    <Chip label="✓ Black confirmed" color="success" size="small"/>}
                                                {whitePlayerConfirmed &&
                                                    <Chip label="✓ White confirmed" color="success" size="small"/>}
                                            </Stack>
                                        </Paper>

                                        {score && !isScoreLoading && (
                                            <Paper elevation={1} sx={{p: 2}}>
                                                <Typography variant="h6" gutterBottom>
                                                    📊 Score Preview
                                                    ({gameSettings.scoringSystem === 'CHINESE' ? 'Chinese' : 'Japanese'} Rules)
                                                </Typography>
                                                <Stack spacing={1}>
                                                    <Box sx={{display: 'flex', justifyContent: 'space-between'}}>
                                                        <Typography>⚫ Black:</Typography>
                                                        <Typography fontWeight="bold">{score.blackScore}</Typography>
                                                    </Box>
                                                    <Typography variant="caption" color="text.secondary">
                                                        {gameSettings.scoringSystem === 'CHINESE'
                                                            ? `(${score.blackStones} stones + ${score.blackTerritory} territory)`
                                                            : `(${score.blackTerritory} territory + ${blackCaptures} captures)`
                                                        }
                                                    </Typography>
                                                    <Box sx={{display: 'flex', justifyContent: 'space-between'}}>
                                                        <Typography>⚪ White:</Typography>
                                                        <Typography fontWeight="bold">{score.whiteScore}</Typography>
                                                    </Box>
                                                    <Typography variant="caption" color="text.secondary">
                                                        {gameSettings.scoringSystem === 'CHINESE'
                                                            ? `(${score.whiteStones} stones + ${score.whiteTerritory} territory + ${score.komi} komi)`
                                                            : `(${score.whiteTerritory} territory + ${whiteCaptures} captures + ${score.komi} komi)`
                                                        }
                                                    </Typography>
                                                    <Alert severity={score.winner === "DRAW" ? "info" : "success"}
                                                           sx={{mt: 1}}>
                                                        {score.winner !== "DRAW"
                                                            ? `${score.winner === "BLACK" ? "⚫" : "⚪"} ${score.winner} leads by ${score.scoreDifference} points`
                                                            : "🤝 Game is tied"
                                                        }
                                                    </Alert>
                                                </Stack>
                                            </Paper>
                                        )}

                                        <Stack direction="row" spacing={2}>
                                            <Button
                                                variant="contained"
                                                color="primary"
                                                onClick={confirmDeadStones}
                                                disabled={isConfirmDeadStonesPending}
                                                fullWidth
                                            >
                                                {isConfirmDeadStonesPending ? "Confirming..." : "✓ Confirm Dead Stones"}
                                            </Button>
                                            <Button
                                                variant="outlined"
                                                onClick={resumeGame}
                                                disabled={isResumePending}
                                                fullWidth
                                            >
                                                {isResumePending ? "Resuming..." : "🔄 Resume Game"}
                                            </Button>
                                        </Stack>
                                        {bothPlayersReady && (
                                            <Alert severity="success">
                                                ✓ Both players ready! Scoring will be calculated soon...
                                            </Alert>
                                        )}
                                    </Stack>
                                ) : (
                                    <Stack spacing={2}>
                                        <Stack direction="row" spacing={2}>
                                            <Button
                                                variant="outlined"
                                                onClick={handlePass}
                                                disabled={!isMyTurn || isPassPending || isGameOver || isAiMoveInProgress || isCurrentPlayerAi}
                                                fullWidth
                                            >
                                                {isPassPending ? "Passing..." : "Pass"}
                                            </Button>
                                            <Button
                                                variant="outlined"
                                                color="error"
                                                onClick={handleResign}
                                                disabled={isGameOver || isResignPending}
                                                fullWidth
                                            >
                                                {isResignPending ? "Resigning..." : "🏳️ Resign"}
                                            </Button>
                                        </Stack>

                                        {!isGameOver && !isInScoringPhase && (
                                            <Stack direction="row" spacing={2}>
                                                <Button
                                                    variant="contained"
                                                    color="secondary"
                                                    onClick={handlePlayVsAi}
                                                    fullWidth
                                                >
                                                    🤖 Play vs AI
                                                </Button>

                                                {isAdmin && (
                                                    <Button
                                                        variant={areAllPlayersAiControlled() ? "contained" : "outlined"}
                                                        color="secondary"
                                                        onClick={handleAiVsAi}
                                                        fullWidth
                                                    >
                                                        🤖 vs 🤖 {areAllPlayersAiControlled() ? "(Stop)" : "(Start)"}
                                                    </Button>
                                                )}
                                            </Stack>
                                        )}

                                        {isAiMoveInProgress && (
                                            <Alert severity="info" icon={<CircularProgress size={20}/>}>
                                                🤖 AI is thinking...
                                            </Alert>
                                        )}

                                        {isGameOver && (
                                            <Paper elevation={3}
                                                   sx={{p: 3, bgcolor: 'success.light', textAlign: 'center'}}>
                                                <Typography variant="h4" gutterBottom>
                                                    🏆 Game Over!
                                                </Typography>
                                                <Typography variant="h6" gutterBottom>
                                                    {status.replace("_", " ")}
                                                </Typography>

                                                {score && (
                                                    <Box sx={{mt: 2}}>
                                                        <Typography variant="h6" gutterBottom>
                                                            Final Score
                                                            ({gameSettings.scoringSystem === 'CHINESE' ? 'Chinese' : 'Japanese'} Rules)
                                                        </Typography>
                                                        <Stack spacing={1}>
                                                            <Box
                                                                sx={{display: 'flex', justifyContent: 'space-between'}}>
                                                                <Typography>⚫ Black:</Typography>
                                                                <Typography
                                                                    fontWeight="bold">{score.blackScore}</Typography>
                                                            </Box>
                                                            <Box
                                                                sx={{display: 'flex', justifyContent: 'space-between'}}>
                                                                <Typography>⚪ White:</Typography>
                                                                <Typography
                                                                    fontWeight="bold">{score.whiteScore}</Typography>
                                                            </Box>
                                                            <Typography variant="h6" sx={{mt: 1}}>
                                                                {score.winner !== "DRAW"
                                                                    ? `${score.winner === "BLACK" ? "⚫ Black" : "⚪ White"} wins by ${score.scoreDifference} points`
                                                                    : "🤝 The game is a draw"
                                                                }
                                                            </Typography>
                                                        </Stack>
                                                    </Box>
                                                )}
                                            </Paper>
                                        )}
                                    </Stack>
                                )}
                            </Box>
                        </Paper>
                    </Box>

                    <Box sx={{flex: '1 1 35%'}}>
                        <GameInfo
                            blackCaptures={blackCaptures}
                            whiteCaptures={whiteCaptures}
                            currentPlayer={currentPlayer}
                            status={status}
                            consecutivePasses={consecutivePasses}
                            komi={gameSettings.komi}
                            boardSize={gameSettings.boardSize}
                            myColor={myColor}
                            scoringSystem={gameSettings.scoringSystem}
                            blackTimeMs={blackTimeMs}
                            whiteTimeMs={whiteTimeMs}
                            blackTimeFormatted={blackTimeFormatted}
                            whiteTimeFormatted={whiteTimeFormatted}
                            isBlackTimerActive={isBlackActive}
                            isWhiteTimerActive={isWhiteActive}
                        />
                    </Box>
                </Stack>
            </Container>
        </Box>
    );
}
