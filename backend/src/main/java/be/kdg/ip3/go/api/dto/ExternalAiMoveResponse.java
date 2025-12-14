package be.kdg.ip3.go.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ExternalAiMoveResponse(
        @JsonProperty("game_name") String gameName,
        @JsonProperty("game_status") String gameStatus,
        @JsonProperty("row") Integer row,
        @JsonProperty("col") Integer col,
        @JsonProperty("is_pass") boolean isPass,
        @JsonProperty("is_resign") boolean isResign
) {
    public AiMoveResponseDto toInternalDto() {
        if (isResign || isPass) {
            return AiMoveResponseDto.pass();
        }
        if (row != null && col != null) {
            return AiMoveResponseDto.move(row, col);
        }
        return AiMoveResponseDto.noValidMoves();
    }
}
