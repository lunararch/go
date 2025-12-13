package be.kdg.ip3.go.application;

import be.kdg.ip3.go.domain.GameId;
import be.kdg.ip3.go.domain.GoGame;
import be.kdg.ip3.go.messaging.GameEventPublisher;
import be.kdg.ip3.go.messaging.events.AchievementAcquiredEvent;
import be.kdg.ip3.go.service.GameRegistrationService;
import be.kdg.ip3.go.shared.ProfileId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class GoAchievementService {

    private static final Logger logger = LoggerFactory.getLogger(GoAchievementService.class);

    private final GameEventPublisher gameEventPublisher;
    private final GameRegistrationService gameRegistrationService;

    private final Map<String, Set<String>> playerAchievements = new ConcurrentHashMap<>();
    
    private final Map<String, Set<String>> newAchievements = new ConcurrentHashMap<>();
    
    private final Map<String, Map<ProfileId, GameStats>> gameStats = new ConcurrentHashMap<>();

    public GoAchievementService(GameEventPublisher gameEventPublisher,
                                GameRegistrationService gameRegistrationService) {
        this.gameEventPublisher = gameEventPublisher;
        this.gameRegistrationService = gameRegistrationService;
    }

    public void checkAfterStonePlacement(GoGame game, ProfileId playerId, int row, int col, int capturedStones) {
        String gameId = game.getGameId().id();
        
        gameStats.putIfAbsent(gameId, new ConcurrentHashMap<>());
        Map<ProfileId, GameStats> stats = gameStats.get(gameId);
        stats.putIfAbsent(playerId, new GameStats());
        GameStats playerStats = stats.get(playerId);
        
        playerStats.moveCount++;
        
        if (playerStats.moveCount == 1) {
            unlockAchievement(gameId, playerId.id(), "FIRST_STONE");
        }

        if (capturedStones > 0) {
            playerStats.totalCaptures += capturedStones;
            
            if (playerStats.totalCaptures == 1) {
                unlockAchievement(gameId, playerId.id(), "STONE_CAPTURER");
            }
            
            if (playerStats.totalCaptures >= 5 && !hasAchievement(gameId, playerId.id(), "FIVE_CAPTURES")) {
                unlockAchievement(gameId, playerId.id(), "FIVE_CAPTURES");
            }
            
            if (playerStats.totalCaptures >= 10 && !hasAchievement(gameId, playerId.id(), "TEN_CAPTURES")) {
                unlockAchievement(gameId, playerId.id(), "TEN_CAPTURES");
            }
        }

        int boardSize = game.getBoardSize();
        boolean isCorner = (row == 0 && col == 0) || 
                          (row == 0 && col == boardSize - 1) ||
                          (row == boardSize - 1 && col == 0) ||
                          (row == boardSize - 1 && col == boardSize - 1);
        
        if (isCorner) {
            playerStats.cornersPlaced++;
            if (playerStats.cornersPlaced >= 4) {
                unlockAchievement(gameId, playerId.id(), "CORNER_CONTROL");
            }
        }

        boolean isEdge = row == 0 || row == boardSize - 1 || col == 0 || col == boardSize - 1;
        if (isEdge) {
            playerStats.edgeStonesPlaced++;
            if (playerStats.edgeStonesPlaced >= 10) {
                unlockAchievement(gameId, playerId.id(), "EDGE_MASTER");
            }
        }

        if (playerStats.moveCount == 50) {
            unlockAchievement(gameId, playerId.id(), "FIFTY_MOVES");
        } else if (playerStats.moveCount >= 100) {
            unlockAchievement(gameId, playerId.id(), "HUNDRED_MOVES");
        }
    }

    public void checkAfterPass(GoGame game, ProfileId playerId) {
        String gameId = game.getGameId().id();
        
        unlockAchievement(gameId, playerId.id(), "PATIENT_PLAYER");
    }

    public void checkAtGameEnd(GoGame game, ProfileId winnerId, int winnerScore, int loserScore) {
        String gameId = game.getGameId().id();
        
        Map<ProfileId, GameStats> stats = gameStats.get(gameId);
        if (stats == null) {
            return;
        }

        if (winnerId != null) {
            unlockAchievement(gameId, winnerId.id(), "VICTORY");

            int scoreDifference = Math.abs(winnerScore - loserScore);
            if (scoreDifference >= 20) {
                unlockAchievement(gameId, winnerId.id(), "DOMINANT_VICTORY");
            }
        }

        for (Map.Entry<ProfileId, GameStats> entry : stats.entrySet()) {
            ProfileId playerId = entry.getKey();
            GameStats playerStats = entry.getValue();
            
            unlockAchievement(gameId, playerId.id(), "SURVIVOR");

            if (playerStats.moveCount >= 30) {
                unlockAchievement(gameId, playerId.id(), "STRATEGIC_MIND");
            }
        }
        
        clearGameAchievements(gameId);
    }

    private void unlockAchievement(String gameId, String playerId, String achievementCode) {
        String key = gameId + ":" + playerId;

        playerAchievements.putIfAbsent(key, ConcurrentHashMap.newKeySet());
        Set<String> achievements = playerAchievements.get(key);

        if (achievements.add(achievementCode)) {
            logger.info("🏆 Achievement unlocked: {} for player {} in game {}", achievementCode, playerId, gameId);

            newAchievements.putIfAbsent(key, ConcurrentHashMap.newKeySet());
            newAchievements.get(key).add(achievementCode);

            GameId platformGameId = gameRegistrationService.getPlatformGameId();
            if (platformGameId != null) {
                AchievementAcquiredEvent event = new AchievementAcquiredEvent(
                        playerId,
                        achievementCode,
                        platformGameId.id(),
                        gameId
                );
                gameEventPublisher.publishAchievementAcquired(event);
            } else {
                logger.warn("⚠️ Cannot send achievement to platform: game not yet registered");
            }
        }
    }

    private boolean hasAchievement(String gameId, String playerId, String achievementCode) {
        String key = gameId + ":" + playerId;
        Set<String> achievements = playerAchievements.get(key);
        return achievements != null && achievements.contains(achievementCode);
    }

    public Map<String, Set<String>> getAndClearNewAchievements(String gameId) {
        Map<String, Set<String>> result = new ConcurrentHashMap<>();
        
        newAchievements.entrySet().stream()
                .filter(entry -> entry.getKey().startsWith(gameId + ":"))
                .forEach(entry -> {
                    String playerId = entry.getKey().substring((gameId + ":").length());
                    result.put(playerId, Set.copyOf(entry.getValue()));
                });
        
        newAchievements.entrySet().removeIf(entry -> entry.getKey().startsWith(gameId + ":"));
        
        return result;
    }

    public void clearGameAchievements(String gameId) {
        playerAchievements.keySet().removeIf(key -> key.startsWith(gameId + ":"));
        newAchievements.keySet().removeIf(key -> key.startsWith(gameId + ":"));
        gameStats.remove(gameId);
    }

    private static class GameStats {
        int moveCount = 0;
        int totalCaptures = 0;
        int cornersPlaced = 0;
        int edgeStonesPlaced = 0;
    }
}
