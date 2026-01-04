import {useEffect, useRef, useState} from 'react';
import type {GameStateResponse, StoneColor} from '../services/goApi';
import {executeAiMove} from '../services/goApi';
import {useQueryClient} from '@tanstack/react-query';

export interface AiPlayerConfig {
    color: StoneColor;
    enabled: boolean;
}

interface UseGoAiOptions {
    gameId: string;
    gameState: GameStateResponse | undefined;
    currentUserId?: string | null;
    blackPlayerId?: string;
    whitePlayerId?: string;
}

export function useGoAi({
    gameId,
    gameState,
    currentUserId,
    blackPlayerId,
    whitePlayerId,
}: UseGoAiOptions) {
    const queryClient = useQueryClient();
    const [aiPlayers, setAiPlayers] = useState<AiPlayerConfig[]>([]);
    const [isProcessingMove, setIsProcessingMove] = useState(false);
    const isProcessingMoveRef = useRef(false);
    const lastProcessedTurnRef = useRef<string | null>(null);
    const hasAutoEnabledAi = useRef(false);

    const isAiPlayerId = (odcUserId: string | undefined) => {
        return odcUserId?.startsWith('AI-') ?? false;
    };

    const enableAiForColor = (color: StoneColor) => {
        setAiPlayers((prev) => {
            const existing = prev.find((p) => p.color === color);
            if (existing) {
                return prev.map((p) => (p.color === color ? { ...p, enabled: true } : p));
            }
            return [...prev, { color, enabled: true }];
        });
        console.log(`🤖 AI enabled for ${color}`);
    };

    const disableAiForColor = (color: StoneColor) => {
        setAiPlayers((prev) => prev.map((p) => (p.color === color ? { ...p, enabled: false } : p)));
        console.log(`🤖 AI disabled for ${color}`);
    };

    const toggleAiForColor = (color: StoneColor) => {
        setAiPlayers((prev) => {
            const existing = prev.find((p) => p.color === color);
            if (existing) {
                return prev.map((p) => (p.color === color ? { ...p, enabled: !p.enabled } : p));
            }
            return [...prev, { color, enabled: true }];
        });
    };

    const isAiControlled = (color: StoneColor) => {
        return aiPlayers.some((p) => p.color === color && p.enabled);
    };

    const getMyColor = (): StoneColor | null => {
        if (currentUserId === blackPlayerId) return 'BLACK';
        if (currentUserId === whitePlayerId) return 'WHITE';
        return null;
    };

    const enableAiForOpponent = () => {
        const myColor = getMyColor();
        if (!myColor) return;

        const opponentColor: StoneColor = myColor === 'BLACK' ? 'WHITE' : 'BLACK';
        enableAiForColor(opponentColor);
        console.log(`🤖 AI enabled for opponent (${opponentColor})`);
    };

    const enableAiForSelf = () => {
        const myColor = getMyColor();
        if (myColor) {
            enableAiForColor(myColor);
            console.log(`🤖 AI takeover enabled for ${myColor} (self)`);
        }
    };

    const enableAiForAllPlayers = () => {
        enableAiForColor('BLACK');
        enableAiForColor('WHITE');
        console.log(`🤖 AI enabled for ALL players (full auto-play mode)`);
    };

    const disableAiForAllPlayers = () => {
        disableAiForColor('BLACK');
        disableAiForColor('WHITE');
        console.log(`🤖 AI disabled for ALL players`);
    };

    const areAllPlayersAiControlled = () => {
        return isAiControlled('BLACK') && isAiControlled('WHITE');
    };

    const disableAiForSelf = () => {
        const myColor = getMyColor();
        if (myColor) {
            disableAiForColor(myColor);
        }
    };

    const isSelfAiControlled = () => {
        const myColor = getMyColor();
        return myColor ? isAiControlled(myColor) : false;
    };

    useEffect(() => {
        if (hasAutoEnabledAi.current) return;
        if (!blackPlayerId && !whitePlayerId) return;

        const checkAiPlayerId = (odcUserId: string | undefined) => odcUserId?.startsWith('AI-') ?? false;

        const aiColors: StoneColor[] = [];
        if (checkAiPlayerId(blackPlayerId)) aiColors.push('BLACK');
        if (checkAiPlayerId(whitePlayerId)) aiColors.push('WHITE');

        if (aiColors.length > 0) {
            console.log('🤖 Auto-detecting AI players:', aiColors);
            aiColors.forEach((color) => {
                setAiPlayers((prev) => {
                    const existing = prev.find((p) => p.color === color);
                    if (existing) {
                        return prev.map((p) => (p.color === color ? {...p, enabled: true} : p));
                    }
                    return [...prev, {color, enabled: true}];
                });
            });
            hasAutoEnabledAi.current = true;
        }
    }, [blackPlayerId, whitePlayerId]);

    useEffect(() => {
        if (!gameState) return;
        if (gameState.status !== 'IN_PROGRESS') return;

        const currentColor = gameState.currentPlayer as StoneColor;

        const isCurrentPlayerAi = aiPlayers.some((p) => p.color === currentColor && p.enabled);
        if (!isCurrentPlayerAi) return;

        const stoneCount = gameState.board.flat().filter(cell => cell !== 'EMPTY').length;
        const moveKey = `${stoneCount}-${currentColor}`;

        if (lastProcessedTurnRef.current === moveKey) {
            console.log(`🤖 Skipping duplicate move for ${moveKey}`);
            return;
        }

        if (isProcessingMoveRef.current || isProcessingMove) {
            console.log(`🤖 Move already in progress, skipping`);
            return;
        }

        const makeAiMove = async () => {
            isProcessingMoveRef.current = true;
            lastProcessedTurnRef.current = moveKey;
            setIsProcessingMove(true);

            console.log(`🤖 AI thinking for ${currentColor}...`);
            await new Promise((resolve) => setTimeout(resolve, 500 + Math.random() * 500));

            try {
                console.log(`🤖 Executing AI move for ${currentColor}...`);
                const updatedGameState = await executeAiMove(gameId);

                console.log(`🤖 AI move executed for ${currentColor}, new current player: ${updatedGameState.currentPlayer}`);
                queryClient.setQueryData(['go-game-state', gameId], updatedGameState);

            } catch (error) {
                console.error(`🤖 AI move failed for ${currentColor}:`, error);
                lastProcessedTurnRef.current = null;

                await queryClient.invalidateQueries({
                    queryKey: ['go-game-state', gameId],
                });
            } finally {
                isProcessingMoveRef.current = false;
                setIsProcessingMove(false);
            }
        };

        makeAiMove();
    }, [
        gameState,
        gameId,
        aiPlayers,
        isProcessingMove,
        queryClient,
    ]);

    return {
        aiPlayers,
        enableAiForColor,
        disableAiForColor,
        toggleAiForColor,
        isAiControlled,
        isAiPlayerId,
        enableAiForOpponent,
        enableAiForSelf,
        disableAiForSelf,
        isSelfAiControlled,
        enableAiForAllPlayers,
        disableAiForAllPlayers,
        areAllPlayersAiControlled,
        isAiMoveInProgress: isProcessingMove,
        myColor: getMyColor(),
    };
}
