package be.kdg.ip3.go.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record ExternalAiMoveRequest(
        @JsonProperty("game_id") String gameId,
        @JsonProperty("game_name") String gameName,
        @JsonProperty("board_size") int boardSize,
        @JsonProperty("board") String[][] board,
        @JsonProperty("current_player") String currentPlayer,
        @JsonProperty("ai_player") String aiPlayer,
        @JsonProperty("komi") double komi,
        @JsonProperty("black_captures") int blackCaptures,
        @JsonProperty("white_captures") int whiteCaptures,
        @JsonProperty("consecutive_passes") int consecutivePasses,
        @JsonProperty("last_move") int[] lastMove,
        @JsonProperty("move_history") List<int[]> moveHistory
) {
}
