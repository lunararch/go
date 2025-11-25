package be.kdg.ip3.go.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CreateGameRequest(
        String gameId,
        
        @NotNull(message = "Black player ID is required")
        String blackPlayerId,
        
        @NotNull(message = "White player ID is required")
        String whitePlayerId,
        
        @Min(value = 9, message = "Board size must be 9, 13, or 19")
        @Max(value = 19, message = "Board size must be 9, 13, or 19")
        int boardSize,
        
        double komi
) {
    public CreateGameRequest {
        if (boardSize == 0) {
            boardSize = 19;
        }
        if (komi == 0.0) {
            komi = 7.5;
        }
        
        if (boardSize != 9 && boardSize != 13 && boardSize != 19) {
            throw new IllegalArgumentException("Board size must be 9, 13, or 19");
        }
    }
}
