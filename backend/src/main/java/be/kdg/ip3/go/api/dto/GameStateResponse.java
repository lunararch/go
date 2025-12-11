package be.kdg.ip3.go.api.dto;

import be.kdg.ip3.go.domain.GoGame;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public record GameStateResponse(
        String gameId,
        String[][] board,
        int boardSize,
        String currentPlayer,
        String status,
        int blackCaptures,
        int whiteCaptures,
        double komi,
        int consecutivePasses,
        List<PositionDto> deadStones,
        boolean blackPlayerConfirmed,
        boolean whitePlayerConfirmed,
        boolean bothPlayersReady,
        Map<String, List<String>> newAchievements
) {
    public static GameStateResponse from(GoGame game) {
        List<PositionDto> deadStonesList = game.getDeadStones().getDeadPositions().stream()
                .map(pos -> new PositionDto(pos.row(), pos.col()))
                .collect(Collectors.toList());
        
        return new GameStateResponse(
                game.getGameId().id(),
                game.getBoard().toStringArray(),
                game.getBoardSize(),
                game.getCurrentPlayer().name(),
                game.getStatus().name(),
                game.getBlackCaptures(),
                game.getWhiteCaptures(),
                game.getKomi(),
                game.getConsecutivePasses(),
                deadStonesList,
                game.isBlackPlayerConfirmedDeadStones(),
                game.isWhitePlayerConfirmedDeadStones(),
                game.areBothPlayersReady(),
                Map.of()  // Empty map - achievements will be populated by controller
        );
    }

    public record PositionDto(int row, int col) {}
}
