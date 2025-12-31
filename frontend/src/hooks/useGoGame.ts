import {useMutation, useQuery, useQueryClient} from "@tanstack/react-query";
import {
    confirmDeadStones as apiConfirmDeadStones,
    createGame,
    getGameDetails,
    getGameState,
    makeMove as apiMakeMove,
    pass as apiPass,
    resign as apiResign,
    resumeGame as apiResumeGame,
    toggleDeadStone as apiToggleDeadStone
} from "../services/goApi";
import {useEffect, useState} from "react";

const isStandaloneMode = (): boolean => {
  const urlParams = new URLSearchParams(window.location.search);
  return urlParams.get('standalone') === 'true';
};

export function useGoGame(gameId: string) {
  const queryClient = useQueryClient();
  const [attemptedCreate, setAttemptedCreate] = useState(false);

  const urlParams = new URLSearchParams(window.location.search);
  const myIdParam = urlParams.get('myId');
  const participantsParam = urlParams.get('participants');
  const participants = participantsParam ? participantsParam.split(',').filter(p => p.trim() !== '') : [];

  const standalone = isStandaloneMode();
  const currentUserId = myIdParam || (standalone ? sessionStorage.getItem('standalone_player_id') : null);
  
  const isHost = standalone || participants.length === 0 || participants[0] === currentUserId || currentUserId === participants[0];

  const { data: gameDetails, refetch: refetchDetails } = useQuery({
      queryKey: ["go-game-details", gameId],
      queryFn: () => getGameDetails(gameId),
      enabled: !!gameId && (attemptedCreate || !isHost),
    staleTime: 30000,
      retry: 3,
      retryDelay: 1000,
    refetchInterval: (query) => {
        return !query.state.data && (attemptedCreate || !isHost) ? 2000 : false;
    },
  });

  const {
    data: gameState,
    isLoading,
    isError,
    refetch: refetchState,
  } = useQuery({
      queryKey: ["go-game-state", gameId],
      queryFn: () => getGameState(gameId),
      enabled: !!gameId && (attemptedCreate || !isHost),
    refetchInterval: (query) => {
      const data = query.state.data;

        if (!data && (attemptedCreate || !isHost)) return 3000;
      return data?.status === "IN_PROGRESS" || data?.status === "SCORING" ? 3000 : false;
    },
    refetchOnWindowFocus: true,
      retry: 3,
      retryDelay: 1000,
  });

  useEffect(() => {
    if (!isHost && gameState && !attemptedCreate) {
      console.log('Non-host detected existing game, enabling queries');
      setAttemptedCreate(true);
    }
  }, [isHost, gameState, attemptedCreate]);

  const createGameMutation = useMutation({
    mutationFn: async (settings?: { boardSize?: number; komi?: number; timeControlMinutes?: number }) => {
      console.log('Creating Go game with participants:', participants);
      
      const blackPlayerId = standalone
        ? currentUserId || `local-player-${Date.now()}`
        : (participants[0] || currentUserId || undefined);
      const whitePlayerId = standalone 
        ? 'AI-WHITE' 
        : (participants[1] || (blackPlayerId ? 'AI-WHITE' : undefined));
      
      console.log('Black player:', blackPlayerId, 'White player:', whitePlayerId);
      console.log('Game settings:', settings);
      console.log('Standalone mode:', standalone);
      
      return createGame({
        gameId: gameId,
        blackPlayerId,
        whitePlayerId,
        boardSize: settings?.boardSize,
        komi: settings?.komi,
        timeControlMinutes: settings?.timeControlMinutes,
      });
    },
      onSuccess: async () => {
      console.log('Go game created successfully');
      setAttemptedCreate(true);
          await queryClient.invalidateQueries({queryKey: ["go-game-state", gameId]});
          await queryClient.invalidateQueries({queryKey: ["go-game-details", gameId]});
          await refetchState();
          await refetchDetails();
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
      if (isError && !attemptedCreate) {
      console.log(`Go game ${gameId} not found, waiting for host to create...`);
    }
  }, [isError, attemptedCreate, gameId]);

  const moveMutation = useMutation({
    mutationFn: ({ row, col }: { row: number; col: number }) =>
        apiMakeMove(gameId, row, col),
      onSuccess: async () => {
          await queryClient.invalidateQueries({queryKey: ["go-game-state", gameId]});
    },
  });

  const passMutation = useMutation({
      mutationFn: () => apiPass(gameId),
      onSuccess: async () => {
          await queryClient.invalidateQueries({queryKey: ["go-game-state", gameId]});
    },
  });

  const resumeMutation = useMutation({
      mutationFn: () => apiResumeGame(gameId),
      onSuccess: async () => {
          await queryClient.invalidateQueries({queryKey: ["go-game-state", gameId]});
    },
  });

  const toggleDeadStoneMutation = useMutation({
    mutationFn: ({ row, col }: { row: number; col: number }) =>
        apiToggleDeadStone(gameId, row, col),
      onSuccess: async () => {
          await queryClient.invalidateQueries({queryKey: ["go-game-state", gameId]});
    },
  });

  const confirmDeadStonesMutation = useMutation({
      mutationFn: () => apiConfirmDeadStones(gameId),
      onSuccess: async () => {
          await queryClient.invalidateQueries({queryKey: ["go-game-state", gameId]});
    },
  });

  const resignMutation = useMutation({
      mutationFn: () => apiResign(gameId),
      onSuccess: async () => {
          await queryClient.invalidateQueries({queryKey: ["go-game-state", gameId]});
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
      attemptedCreate,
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
