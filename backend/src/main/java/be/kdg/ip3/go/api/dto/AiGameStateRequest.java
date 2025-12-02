package be.kdg.ip3.go.api.dto;

import be.kdg.ip3.go.domain.GoGame;
import be.kdg.ip3.go.domain.Position;
import be.kdg.ip3.go.domain.StoneColor;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record AiGameStateRequest(
        @JsonProperty("gameId") String gameId,
        @JsonProperty("gameName") String gameName,
        @JsonProperty("boardSize") int boardSize,
        @JsonProperty("board") String[][] board,
        @JsonProperty("currentPlayer") String currentPlayer,
        @JsonProperty("komi") double komi,
        @JsonProperty("blackCaptures") int blackCaptures,
        @JsonProperty("whiteCaptures") int whiteCaptures,
        @JsonProperty("consecutivePasses") int consecutivePasses,
        @JsonProperty("lastMove") int[] lastMove,
        @JsonProperty("moveHistory") List<int[]> moveHistory
) {
    public static AiGameStateRequest from(GoGame game) {
        return from(game, null, List.of());
    }

    public static AiGameStateRequest from(GoGame game, Position lastMove, List<Position> moveHistory) {
        int[] lastMoveArray = null;
        if (lastMove != null) {
            lastMoveArray = new int[]{lastMove.row(), lastMove.col()};
        }
        
        List<int[]> moveHistoryArray = moveHistory.stream()
                .map(pos -> new int[]{pos.row(), pos.col()})
                .toList();
        
        return new AiGameStateRequest(
                game.getGameId().id(),
                "go",
                game.getBoardSize(),
                game.getBoard().toStringArray(),
                game.getCurrentPlayer().name(),
                game.getKomi(),
                game.getBlackCaptures(),
                game.getWhiteCaptures(),
                game.getConsecutivePasses(),
                lastMoveArray,
                moveHistoryArray
        );
    }

    public StoneColor getStoneAt(int row, int col) {
        if (row < 0 || row >= boardSize || col < 0 || col >= boardSize) {
            return StoneColor.EMPTY;
        }
        String value = board[row][col];
        return switch (value) {
            case "BLACK" -> StoneColor.BLACK;
            case "WHITE" -> StoneColor.WHITE;
            default -> StoneColor.EMPTY;
        };
    }

    public boolean isEmpty(int row, int col) {
        return getStoneAt(row, col) == StoneColor.EMPTY;
    }

    public StoneColor getCurrentPlayerColor() {
        return "BLACK".equals(currentPlayer) ? StoneColor.BLACK : StoneColor.WHITE;
    }
}
