package be.kdg.ip3.go.api.dto;

import be.kdg.ip3.go.domain.Position;
import be.kdg.ip3.go.domain.StoneColor;
import be.kdg.ip3.go.domain.scoring.ScoringResult;

import java.util.List;
import java.util.stream.Collectors;

public record ScoreResponse(
        double blackScore,
        double whiteScore,
        int blackTerritory,
        int whiteTerritory,
        int blackStones,
        int whiteStones,
        int blackDeadStonesCaptured,
        int whiteDeadStonesCaptured,
        double komi,
        String winner,
        double scoreDifference,
        List<PositionDto> blackTerritoryPositions,
        List<PositionDto> whiteTerritoryPositions,
        List<PositionDto> neutralPositions,
        List<DeadStoneDto> deadStones
) {
    public record PositionDto(int row, int col) {
        public static PositionDto from(Position position) {
            return new PositionDto(position.row(), position.col());
        }
    }
    
    public record DeadStoneDto(int row, int col, String originalColor) {
        public static DeadStoneDto from(Position position, StoneColor color) {
            return new DeadStoneDto(position.row(), position.col(), color.name());
        }
    }
    
    public static ScoreResponse from(ScoringResult result) {
        List<PositionDto> blackTerritory = result.blackTerritoryPositions().stream()
                .map(PositionDto::from)
                .collect(Collectors.toList());
        
        List<PositionDto> whiteTerritory = result.whiteTerritoryPositions().stream()
                .map(PositionDto::from)
                .collect(Collectors.toList());
        
        List<PositionDto> neutral = result.neutralPositions().stream()
                .map(PositionDto::from)
                .collect(Collectors.toList());
        
        List<DeadStoneDto> deadStones = result.deadStonesMap().entrySet().stream()
                .map(e -> DeadStoneDto.from(e.getKey(), e.getValue()))
                .collect(Collectors.toList());
        
        return new ScoreResponse(
                result.blackScore(),
                result.whiteScore(),
                result.blackTerritory(),
                result.whiteTerritory(),
                result.blackStones(),
                result.whiteStones(),
                result.blackDeadStonesCaptured(),
                result.whiteDeadStonesCaptured(),
                result.komi(),
                result.winner() != null ? result.winner().name() : "DRAW",
                result.scoreDifference(),
                blackTerritory,
                whiteTerritory,
                neutral,
                deadStones
        );
    }
}
