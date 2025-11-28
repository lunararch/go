import { useState, useEffect, useRef, useCallback } from 'react';
import { executeAiMove } from '../services/goApi';
import type { GameStateResponse, StoneColor } from '../services/goApi';
import { useQueryClient } from '@tanstack/react-query';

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
    token?: string | null;
}

export function useGoAi({
    gameId,
    gameState,
    currentUserId,
    blackPlayerId,
    whitePlayerId,
    token,
}: UseGoAiOptions) {
    const queryClient = useQueryClient();
    const [aiPlayers, setAiPlayers] = useState<AiPlayerConfig[]>([]);
    const [isProcessingMove, setIsProcessingMove] = useState(false);
    const isProcessingMoveRef = useRef(false);
    const lastProcessedTurnRef = useRef<string | null>(null);
    const hasAutoEnabledAi = useRef(false);

    const isAiPlayerId = useCallback((odcUserId: string | undefined) => {
        return odcUserId?.startsWith('AI-') ?? false;
    }, []);

    const enableAiForColor = useCallback((color: StoneColor) => {
        setAiPlayers((prev) => {
            const existing = prev.find((p) => p.color === color);
            if (existing) {
                return prev.map((p) => (p.color === color ? { ...p, enabled: true } : p));
            }
            return [...prev, { color, enabled: true }];
        });
        console.log(`🤖 AI enabled for ${color}`);
    }, []);

    const disableAiForColor = useCallback((color: StoneColor) => {
        setAiPlayers((prev) => prev.map((p) => (p.color === color ? { ...p, enabled: false } : p)));
        console.log(`🤖 AI disabled for ${color}`);
    }, []);

    const toggleAiForColor = useCallback((color: StoneColor) => {
        setAiPlayers((prev) => {
            const existing = prev.find((p) => p.color === color);
            if (existing) {
                return prev.map((p) => (p.color === color ? { ...p, enabled: !p.enabled } : p));
            }
            return [...prev, { color, enabled: true }];
        });
    }, []);

    const isAiControlled = useCallback(
        (color: StoneColor) => {
            return aiPlayers.some((p) => p.color === color && p.enabled);
        },
        [aiPlayers]
    );

    const getMyColor = useCallback((): StoneColor | null => {
        if (currentUserId === blackPlayerId) return 'BLACK';
        if (currentUserId === whitePlayerId) return 'WHITE';
        return null;
    }, [currentUserId, blackPlayerId, whitePlayerId]);

    const enableAiForOpponent = useCallback(() => {
        const myColor = getMyColor();
        if (!myColor) return;

        const opponentColor: StoneColor = myColor === 'BLACK' ? 'WHITE' : 'BLACK';
        enableAiForColor(opponentColor);
        console.log(`🤖 AI enabled for opponent (${opponentColor})`);
    }, [getMyColor, enableAiForColor]);

    const enableAiForSelf = useCallback(() => {
        const myColor = getMyColor();
        if (myColor) {
            enableAiForColor(myColor);
            console.log(`🤖 AI takeover enabled for ${myColor} (self)`);
        }
    }, [getMyColor, enableAiForColor]);

    const enableAiForAllPlayers = useCallback(() => {
        enableAiForColor('BLACK');
        enableAiForColor('WHITE');
        console.log(`🤖 AI enabled for ALL players (full auto-play mode)`);
    }, [enableAiForColor]);

    const disableAiForAllPlayers = useCallback(() => {
        disableAiForColor('BLACK');
        disableAiForColor('WHITE');
        console.log(`🤖 AI disabled for ALL players`);
    }, [disableAiForColor]);

    const areAllPlayersAiControlled = useCallback(() => {
        return isAiControlled('BLACK') && isAiControlled('WHITE');
    }, [isAiControlled]);

    const disableAiForSelf = useCallback(() => {
        const myColor = getMyColor();
        if (myColor) {
            disableAiForColor(myColor);
        }
    }, [getMyColor, disableAiForColor]);

    const isSelfAiControlled = useCallback(() => {
        const myColor = getMyColor();
        return myColor ? isAiControlled(myColor) : false;
    }, [getMyColor, isAiControlled]);

    useEffect(() => {
        if (hasAutoEnabledAi.current) return;
        if (!blackPlayerId && !whitePlayerId) return;

        const aiColors: StoneColor[] = [];
        if (isAiPlayerId(blackPlayerId)) aiColors.push('BLACK');
        if (isAiPlayerId(whitePlayerId)) aiColors.push('WHITE');

        if (aiColors.length > 0) {
            console.log('🤖 Auto-detecting AI players:', aiColors);
            aiColors.forEach((color) => {
                enableAiForColor(color);
            });
            hasAutoEnabledAi.current = true;
        }
    }, [blackPlayerId, whitePlayerId, enableAiForColor, isAiPlayerId]);

    useEffect(() => {
        if (!gameState) return;
        if (gameState.status !== 'IN_PROGRESS') return;

        const currentColor = gameState.currentPlayer as StoneColor;

        if (!isAiControlled(currentColor)) return;

        const moveKey = `${gameState.blackCaptures}-${gameState.whiteCaptures}-${currentColor}`;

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
                const updatedGameState = await executeAiMove(gameId, token);

                console.log(`🤖 AI move executed for ${currentColor}, new current player: ${updatedGameState.currentPlayer}`);
                queryClient.setQueryData(['go-game-state', gameId, token], updatedGameState);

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
        token,
        isAiControlled,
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
