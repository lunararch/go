package be.kdg.ip3.go.api.dto;

public record AiMoveResponseDto(
        AiGameStatus gameStatus,
        Integer row,
        Integer col
) {
    public enum AiGameStatus {
        MOVE_FOUND,
        PASS,
        NO_VALID_MOVES
    }

    public static AiMoveResponseDto move(int row, int col) {
        return new AiMoveResponseDto(AiGameStatus.MOVE_FOUND, row, col);
    }

    public static AiMoveResponseDto pass() {
        return new AiMoveResponseDto(AiGameStatus.PASS, null, null);
    }

    public static AiMoveResponseDto noValidMoves() {
        return new AiMoveResponseDto(AiGameStatus.NO_VALID_MOVES, null, null);
    }
}
