package be.kdg.ip3.go.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record CreateGameRequest(
        String gameId,
        
        String blackPlayerId,
        
        String whitePlayerId,
        
        @Min(value = 0, message = "Board size must be 0 (default 19), 9, 13, or 19")
        @Max(value = 19, message = "Board size must be 0 (default 19), 9, 13, or 19")
        int boardSize,
        
        double komi,
        
        @Min(value = 1, message = "Time control must be at least 1 minute")
        @Max(value = 180, message = "Time control cannot exceed 180 minutes")
        int timeControlMinutes
) {
    public CreateGameRequest {
        if (boardSize == 0) {
            boardSize = 19;
        }
        if (komi == 0.0) {
            komi = 7.5;
        }
        if (timeControlMinutes == 0) {
            timeControlMinutes = 10;
        }
        
        if (boardSize != 9 && boardSize != 13 && boardSize != 19) {
            throw new IllegalArgumentException("Board size must be 9, 13, or 19");
        }
    }
}
