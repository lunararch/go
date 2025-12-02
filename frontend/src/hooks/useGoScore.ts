import { useQuery } from "@tanstack/react-query";
import { getScore } from "../services/goApi";
import type { ScoreResponse } from "../services/goApi";

export function useGoScore(gameId: string, token?: string | null, enabled: boolean = false) {
  const {
    data: score,
    isLoading: isScoreLoading,
    isError: isScoreError,
    refetch: refetchScore,
  } = useQuery<ScoreResponse>({
    queryKey: ["go-game-score", gameId, token],
    queryFn: () => getScore(gameId, token),
    enabled: !!gameId && !!token && enabled,
    staleTime: 5000,
    refetchOnWindowFocus: false,
  });

  return {
    score,
    isScoreLoading,
    isScoreError,
    refetchScore,
  };
}
