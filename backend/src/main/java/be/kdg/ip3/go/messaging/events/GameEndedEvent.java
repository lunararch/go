package be.kdg.ip3.go.messaging.events;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.time.LocalDateTime;
import java.util.Map;

public record GameEndedEvent(
        String gameId,
        String gameType,
        String winnerId,
        String loserId,
        String result,
        Map<String, Double> scores,
        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        LocalDateTime timestamp
) {
    public GameEndedEvent(String gameId, String winnerId, String loserId, String result, Map<String, Double> scores) {
        this(gameId, "go", winnerId, loserId, result, scores, LocalDateTime.now());
    }
    
    public static GameEndedEvent win(String gameId, String winnerId, String loserId, double winnerScore, double loserScore) {
        return new GameEndedEvent(
                gameId,
                winnerId,
                loserId,
                "win",
                Map.of("winner", winnerScore, "loser", loserScore)
        );
    }
    
    public static GameEndedEvent draw(String gameId, String blackPlayerId, String whitePlayerId, double blackScore, double whiteScore) {
        return new GameEndedEvent(
                gameId,
                null,
                null,
                "draw",
                Map.of("black", blackScore, "white", whiteScore)
        );
    }
    
    public static GameEndedEvent resignation(String gameId, String winnerId, String resignedPlayerId) {
        return new GameEndedEvent(
                gameId,
                winnerId,
                resignedPlayerId,
                "resignation",
                Map.of()
        );
    }
}
