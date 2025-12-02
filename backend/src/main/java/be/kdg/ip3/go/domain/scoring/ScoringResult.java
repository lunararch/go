package be.kdg.ip3.go.domain.scoring;

import be.kdg.ip3.go.domain.Position;
import be.kdg.ip3.go.domain.StoneColor;

import java.util.Map;
import java.util.Set;

public record ScoringResult(
        double blackScore,
        double whiteScore,
        int blackTerritory,
        int whiteTerritory,
        int blackStones,
        int whiteStones,
        int blackDeadStonesCaptured,
        int whiteDeadStonesCaptured,
        double komi,
        StoneColor winner,
        double scoreDifference,
        Set<Position> blackTerritoryPositions,
        Set<Position> whiteTerritoryPositions,
        Set<Position> neutralPositions,
        Map<Position, StoneColor> deadStonesMap
) {
    public static StoneColor determineWinner(double blackScore, double whiteScore) {
        if (blackScore > whiteScore) {
            return StoneColor.BLACK;
        } else if (whiteScore > blackScore) {
            return StoneColor.WHITE;
        }
        return null;
    }

    public static ScoringResult simple(
            double blackScore,
            double whiteScore,
            int blackTerritory,
            int whiteTerritory,
            int blackStones,
            int whiteStones,
            int blackDeadStonesCaptured,
            int whiteDeadStonesCaptured,
            double komi
    ) {
        StoneColor winner = determineWinner(blackScore, whiteScore);
        double diff = Math.abs(blackScore - whiteScore);
        return new ScoringResult(
                blackScore, whiteScore,
                blackTerritory, whiteTerritory,
                blackStones, whiteStones,
                blackDeadStonesCaptured, whiteDeadStonesCaptured,
                komi, winner, diff,
                Set.of(), Set.of(), Set.of(), Map.of()
        );
    }
}
