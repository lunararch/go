package be.kdg.ip3.go.api.dto;

import be.kdg.ip3.go.domain.GoGame;

public record GoGameDto(
        String gameId,
        String[][] board,
        int boardSize,
        String currentPlayer,
        String status,
        String blackPlayerId,
        String whitePlayerId,
        int blackCaptures,
        int whiteCaptures,
        double komi,
        int timeControlMinutes,
        int consecutivePasses,
        String endedAt
) {
    public static GoGameDto from(GoGame game) {
        return new GoGameDto(
                game.getGameId().id(),
                game.getBoard().toStringArray(),
                game.getBoardSize(),
                game.getCurrentPlayer().name(),
                game.getStatus().name(),
                game.getBlackPlayerId().id(),
                game.getWhitePlayerId().id(),
                game.getBlackCaptures(),
                game.getWhiteCaptures(),
                game.getKomi(),
                game.getTimeControlMinutes(),
                game.getConsecutivePasses(),
                game.getEndedAt() != null ? game.getEndedAt().toString() : null
        );
    }
}
