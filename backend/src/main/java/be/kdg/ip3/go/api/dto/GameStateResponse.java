package be.kdg.ip3.go.api.dto;

import be.kdg.ip3.go.domain.GoGame;

public record GameStateResponse(
        String gameId,
        String[][] board,
        int boardSize,
        String currentPlayer,
        String status,
        int blackCaptures,
        int whiteCaptures,
        double komi,
        int consecutivePasses
) {
    public static GameStateResponse from(GoGame game) {
        return new GameStateResponse(
                game.getGameId().id(),
                game.getBoard().toStringArray(),
                game.getBoardSize(),
                game.getCurrentPlayer().name(),
                game.getStatus().name(),
                game.getBlackCaptures(),
                game.getWhiteCaptures(),
                game.getKomi(),
                game.getConsecutivePasses()
        );
    }
}
