const BASE_URL = "/api/game";

export type StoneColor = "BLACK" | "WHITE" | "EMPTY";
export type GameStatus = "IN_PROGRESS" | "WAITING" | "SCORING" | "BLACK_WON" | "WHITE_WON" | "DRAW" | "RESIGNED" | "FINISHED" | "ABANDONED";

export interface GameStateResponse {
  gameId: string;
  board: string[][];
  boardSize: number;
  currentPlayer: StoneColor;
  status: GameStatus;
  blackCaptures: number;
  whiteCaptures: number;
  komi: number;
  consecutivePasses: number;
  deadStones: Array<{row: number; col: number}>;
  blackPlayerConfirmed: boolean;
  whitePlayerConfirmed: boolean;
  bothPlayersReady: boolean;
}

export interface GoGameDto {
  gameId: string;
  board: string[][];
  boardSize: number;
  currentPlayer: StoneColor;
  status: GameStatus;
  blackPlayerId: string;
  whitePlayerId: string;
  blackCaptures: number;
  whiteCaptures: number;
  komi: number;
  timeControlMinutes: number;
  consecutivePasses: number;
  endedAt: string | null;
}

export interface CreateGameRequest {
  gameId?: string;
  blackPlayerId?: string;
  whitePlayerId?: string;
  boardSize?: number;
  komi?: number;
  timeControlMinutes?: number;
}

function getHeaders(token?: string | null) {
  const headers: HeadersInit = {
    "Content-Type": "application/json",
  };
  if (token) {
    headers["Authorization"] = `Bearer ${token}`;
  } else {
    console.warn('⚠️ API request WITHOUT token!');
  }
  return headers;
}

export async function createGame(request: CreateGameRequest, token?: string | null): Promise<GoGameDto> {
  const payload = {
    ...request,
    boardSize: request.boardSize ?? 19,
    komi: request.komi ?? 7.5,
    timeControlMinutes: request.timeControlMinutes ?? 10,
  };
  
  console.log('Creating Go game with payload:', payload);
  
  const res = await fetch(`${BASE_URL}`, {
    method: "POST",
    headers: getHeaders(token),
    body: JSON.stringify(payload),
  });
  if (!res.ok) {
    const errorText = await res.text();
    console.error('Create game failed:', res.status, errorText);
    throw new Error(`Failed to create game: ${errorText}`);
  }
  return res.json();
}

export async function getGameState(gameId: string, token?: string | null): Promise<GameStateResponse> {
  const res = await fetch(`${BASE_URL}/games/${gameId}/state`, {
    headers: getHeaders(token),
  });
  if (!res.ok) throw new Error("Failed to get game state");
  return res.json();
}

export async function getGameDetails(gameId: string, token?: string | null): Promise<GoGameDto> {
  const res = await fetch(`${BASE_URL}/games/${gameId}`, {
    headers: getHeaders(token),
  });
  if (!res.ok) throw new Error("Failed to get game details");
  return res.json();
}

export async function makeMove(
  gameId: string,
  row: number,
  col: number,
  token?: string | null
): Promise<GameStateResponse> {
  console.log(`API makeMove: gameId=${gameId}, row=${row}, col=${col}`);
  const res = await fetch(`${BASE_URL}/games/${gameId}/moves`, {
    method: "POST",
    headers: getHeaders(token),
    body: JSON.stringify({ row, col }),
  });
  if (!res.ok) {
    const error = await res.text();
    console.error(`makeMove failed: ${res.status} - ${error}`);
    throw new Error(error || "Move failed");
  }
  return res.json();
}

export async function pass(gameId: string, token?: string | null): Promise<GameStateResponse> {
  const res = await fetch(`${BASE_URL}/games/${gameId}/pass`, {
    method: "POST",
    headers: getHeaders(token),
  });
  if (!res.ok) throw new Error("Pass failed");
  return res.json();
}

export async function resumeGame(gameId: string, token?: string | null): Promise<GameStateResponse> {
  const res = await fetch(`${BASE_URL}/games/${gameId}/resume`, {
    method: "POST",
    headers: getHeaders(token),
  });
  if (!res.ok) throw new Error("Resume game failed");
  return res.json();
}

export async function toggleDeadStone(
  gameId: string,
  row: number,
  col: number,
  token?: string | null
): Promise<GameStateResponse> {
  const res = await fetch(`${BASE_URL}/games/${gameId}/dead-stones/toggle`, {
    method: "POST",
    headers: getHeaders(token),
    body: JSON.stringify({ row, col }),
  });
  if (!res.ok) throw new Error("Toggle dead stone failed");
  return res.json();
}

export async function confirmDeadStones(gameId: string, token?: string | null): Promise<GameStateResponse> {
  const res = await fetch(`${BASE_URL}/games/${gameId}/dead-stones/confirm`, {
    method: "POST",
    headers: getHeaders(token),
  });
  if (!res.ok) throw new Error("Confirm dead stones failed");
  return res.json();
}

export async function resign(gameId: string, token?: string | null): Promise<GameStateResponse> {
  const res = await fetch(`${BASE_URL}/games/${gameId}/resign`, {
    method: "POST",
    headers: getHeaders(token),
  });
  if (!res.ok) throw new Error("Resign failed");
  return res.json();
}

export async function executeAiMove(gameId: string, token?: string | null): Promise<GameStateResponse> {
  console.log(`API executeAiMove: gameId=${gameId}`);
  const res = await fetch(`${BASE_URL}/games/${gameId}/ai/execute-move`, {
    method: "POST",
    headers: getHeaders(token),
  });
  if (!res.ok) {
    const errorText = await res.text();
    console.error(`executeAiMove failed: ${res.status} - ${errorText}`);
    throw new Error(`Failed to execute AI move: ${errorText}`);
  }
  return res.json();
}

export interface ScoreResponse {
  blackScore: number;
  whiteScore: number;
  blackTerritory: number;
  whiteTerritory: number;
  blackStones: number;
  whiteStones: number;
  blackDeadStonesCaptured: number;
  whiteDeadStonesCaptured: number;
  komi: number;
  winner: string;
  scoreDifference: number;
  blackTerritoryPositions: Array<{row: number; col: number}>;
  whiteTerritoryPositions: Array<{row: number; col: number}>;
  neutralPositions: Array<{row: number; col: number}>;
  deadStones: Array<{row: number; col: number; originalColor: string}>;
}

export async function getScore(gameId: string, token?: string | null): Promise<ScoreResponse> {
  const res = await fetch(`${BASE_URL}/games/${gameId}/score`, {
    headers: getHeaders(token),
  });
  if (!res.ok) throw new Error("Failed to get score");
  return res.json();
}
