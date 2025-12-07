import { useQuery, useMutation, useQueryClient } from "@tanstack/react-query";
import { getGameState, makeMove as apiMakeMove, pass as apiPass, resumeGame as apiResumeGame, getGameDetails, createGame, toggleDeadStone as apiToggleDeadStone, confirmDeadStones as apiConfirmDeadStones, resign as apiResign } from "../services/goApi";
import { useState, useEffect } from "react";

const decodeUserId = (jwt: string | null): string | null => {
  if (!jwt) return null;
  try {
    const payload = JSON.parse(atob(jwt.split('.')[1]));
    return payload.sub || payload.user_id || null;
  } catch {
    return null;
  }
};

export function useGoGame(gameId: string, token?: string | null) {
  const queryClient = useQueryClient();
  const [attemptedCreate, setAttemptedCreate] = useState(false);

  const urlParams = new URLSearchParams(window.location.search);
  const myIdParam = urlParams.get('myId');
  const participantsParam = urlParams.get('participants');
  const participants = participantsParam ? participantsParam.split(',').filter(p => p.trim() !== '') : [];

  const currentUserId = myIdParam || decodeUserId(token || null);

  const { data: gameDetails, refetch: refetchDetails } = useQuery({
    queryKey: ["go-game-details", gameId, token],
    queryFn: () => getGameDetails(gameId, token),
    enabled: !!gameId && !!token,
    staleTime: 30000,
    retry: 1,
    refetchInterval: (query) => {
      return !query.state.data ? 2000 : false;
    },
  });

  const {
    data: gameState,
    isLoading,
    isError,
    refetch: refetchState,
  } = useQuery({
    queryKey: ["go-game-state", gameId, token],
    queryFn: () => getGameState(gameId, token),
    enabled: !!gameId && !!token,
    refetchInterval: (query) => {
      const data = query.state.data;

      if (!data) return 2000;
      return data?.status === "IN_PROGRESS" || data?.status === "SCORING" ? 1000 : false;
    },
    refetchOnWindowFocus: true,
    retry: 1,
  });

  const createGameMutation = useMutation({
    mutationFn: async (settings?: { boardSize?: number; komi?: number; timeControlMinutes?: number }) => {
      console.log('Creating Go game with participants:', participants);
      
      const blackPlayerId = participants[0] || currentUserId || undefined;
      const whitePlayerId = participants[1] || (blackPlayerId ? 'AI-WHITE' : undefined);
      
      console.log('Black player:', blackPlayerId, 'White player:', whitePlayerId);
      console.log('Game settings:', settings);
      
      return createGame({
        gameId: gameId,
        blackPlayerId,
        whitePlayerId,
        boardSize: settings?.boardSize,
        komi: settings?.komi,
        timeControlMinutes: settings?.timeControlMinutes,
      }, token);
    },
    onSuccess: () => {
      console.log('Go game created successfully');
      setAttemptedCreate(true);
      queryClient.invalidateQueries({ queryKey: ["go-game-state", gameId] });
      queryClient.invalidateQueries({ queryKey: ["go-game-details", gameId] });
      refetchState();
      refetchDetails();
    },
    onError: (error) => {
      console.log('Go game creation failed (may already exist):', error);
      setAttemptedCreate(true);
      queryClient.invalidateQueries({ queryKey: ["go-game-state", gameId] });
      queryClient.invalidateQueries({ queryKey: ["go-game-details", gameId] });
      refetchState();
      refetchDetails();
    },
  });


  useEffect(() => {
    if (isError && !attemptedCreate && token) {
      console.log(`Go game ${gameId} not found, waiting for host to create...`);
    }
  }, [isError, attemptedCreate, gameId, token]);

  const moveMutation = useMutation({
    mutationFn: ({ row, col }: { row: number; col: number }) =>
      apiMakeMove(gameId, row, col, token),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["go-game-state", gameId] });
    },
  });

  const passMutation = useMutation({
    mutationFn: () => apiPass(gameId, token),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["go-game-state", gameId] });
    },
  });

  const resumeMutation = useMutation({
    mutationFn: () => apiResumeGame(gameId, token),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["go-game-state", gameId] });
    },
  });

  const toggleDeadStoneMutation = useMutation({
    mutationFn: ({ row, col }: { row: number; col: number }) =>
      apiToggleDeadStone(gameId, row, col, token),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["go-game-state", gameId] });
    },
  });

  const confirmDeadStonesMutation = useMutation({
    mutationFn: () => apiConfirmDeadStones(gameId, token),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["go-game-state", gameId] });
    },
  });

  const resignMutation = useMutation({
    mutationFn: () => apiResign(gameId, token),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["go-game-state", gameId] });
    },
  });

  const board = gameState?.board || [];
  const currentPlayer = gameState?.currentPlayer || "BLACK";
  const status = gameState?.status || "IN_PROGRESS";
  const blackCaptures = gameState?.blackCaptures || 0;
  const whiteCaptures = gameState?.whiteCaptures || 0;
  const consecutivePasses = gameState?.consecutivePasses || 0;
  const boardSize = gameState?.boardSize || 19;
  const komi = gameState?.komi || 7.5;
  const deadStones = gameState?.deadStones || [];
  const blackPlayerConfirmed = gameState?.blackPlayerConfirmed || false;
  const whitePlayerConfirmed = gameState?.whitePlayerConfirmed || false;
  const bothPlayersReady = gameState?.bothPlayersReady || false;

  const isGameOver = status !== "IN_PROGRESS" && status !== "WAITING" && status !== "SCORING";
  const isInScoringPhase = status === "SCORING";

  const myColor =
    currentUserId === gameDetails?.blackPlayerId
      ? "BLACK"
      : currentUserId === gameDetails?.whitePlayerId
      ? "WHITE"
      : null;
  const isMyTurn = !isGameOver && currentPlayer === myColor;

  const opponentId =
    currentUserId === gameDetails?.blackPlayerId
      ? gameDetails?.whitePlayerId
      : gameDetails?.blackPlayerId;

  return {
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
    isLoading: isLoading || createGameMutation.isPending,
    isError: isError && attemptedCreate,
    gameExists: !isError && !isLoading && !!gameState,
    isGameOver,
    isInScoringPhase,
    isMyTurn,
    myId: currentUserId,
    myColor,
    opponentId,
    gameDetails,
    createGame: (settings?: { boardSize?: number; komi?: number; timeControlMinutes?: number }) => createGameMutation.mutate(settings),
    isCreateGamePending: createGameMutation.isPending,
    makeMove: (row: number, col: number) => moveMutation.mutate({ row, col }),
    pass: () => passMutation.mutate(),
    resumeGame: () => resumeMutation.mutate(),
    toggleDeadStone: (row: number, col: number) => toggleDeadStoneMutation.mutate({ row, col }),
    confirmDeadStones: () => confirmDeadStonesMutation.mutate(),
    resign: () => resignMutation.mutate(),
    isMovePending: moveMutation.isPending,
    isPassPending: passMutation.isPending,
    isResumePending: resumeMutation.isPending,
    isToggleDeadStonePending: toggleDeadStoneMutation.isPending,
    isConfirmDeadStonesPending: confirmDeadStonesMutation.isPending,
    isResignPending: resignMutation.isPending,
  };
}
