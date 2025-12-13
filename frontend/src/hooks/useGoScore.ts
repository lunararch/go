import {useQuery} from "@tanstack/react-query";
import type {ScoreResponse} from "../services/goApi";
import {getScore} from "../services/goApi";

export function useGoScore(gameId: string, enabled: boolean = false) {
  const {
    data: score,
    isLoading: isScoreLoading,
    isError: isScoreError,
    refetch: refetchScore,
  } = useQuery<ScoreResponse>({
      queryKey: ["go-game-score", gameId],
      queryFn: () => getScore(gameId),
      enabled: !!gameId && enabled,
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
