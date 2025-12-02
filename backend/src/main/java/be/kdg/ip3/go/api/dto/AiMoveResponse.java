package be.kdg.ip3.go.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AiMoveResponse(
        @JsonProperty("move") MoveDto move,
        @JsonProperty("pass") boolean isPass,
        @JsonProperty("resign") boolean isResign,
        @JsonProperty("confidence") Double confidence,
        @JsonProperty("reasoning") String reasoning
) {
    
    public record MoveDto(
            @JsonProperty("row") int row,
            @JsonProperty("col") int col
    ) {}

    public static AiMoveResponse move(int row, int col) {
        return new AiMoveResponse(new MoveDto(row, col), false, false, null, null);
    }

    public static AiMoveResponse move(int row, int col, double confidence, String reasoning) {
        return new AiMoveResponse(new MoveDto(row, col), false, false, confidence, reasoning);
    }

    public static AiMoveResponse pass() {
        return new AiMoveResponse(null, true, false, null, null);
    }

    public static AiMoveResponse pass(String reasoning) {
        return new AiMoveResponse(null, true, false, null, reasoning);
    }

    public static AiMoveResponse resign() {
        return new AiMoveResponse(null, false, true, null, null);
    }

    public static AiMoveResponse resign(String reasoning) {
        return new AiMoveResponse(null, false, true, null, reasoning);
    }

    public boolean isMove() {
        return move != null && !isPass && !isResign;
    }

    public AiMoveResponseDto toInternalDto() {
        if (isResign) {
            return AiMoveResponseDto.pass();
        }
        if (isPass) {
            return AiMoveResponseDto.pass();
        }
        if (move != null) {
            return AiMoveResponseDto.move(move.row(), move.col());
        }
        return AiMoveResponseDto.noValidMoves();
    }
}
