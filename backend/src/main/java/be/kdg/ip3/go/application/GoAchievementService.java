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

    // Track which achievements each player has earned per game
    private final Map<String, Set<String>> playerAchievements = new ConcurrentHashMap<>();
    
    // Track newly unlocked achievements per player per game (to notify frontend)
    private final Map<String, Set<String>> newAchievements = new ConcurrentHashMap<>();
    
    // Track game statistics for achievements
    private final Map<String, Map<ProfileId, GameStats>> gameStats = new ConcurrentHashMap<>();

    public GoAchievementService(GameEventPublisher gameEventPublisher,
                                GameRegistrationService gameRegistrationService) {
        this.gameEventPublisher = gameEventPublisher;
        this.gameRegistrationService = gameRegistrationService;
    }

    /**
     * Check and award achievements after a stone placement
     */
    public void checkAfterStonePlacement(GoGame game, ProfileId playerId, int row, int col, int capturedStones) {
        String gameId = game.getGameId().id();
        
        // Initialize stats if needed
        gameStats.putIfAbsent(gameId, new ConcurrentHashMap<>());
        Map<ProfileId, GameStats> stats = gameStats.get(gameId);
        stats.putIfAbsent(playerId, new GameStats());
        GameStats playerStats = stats.get(playerId);
        
        // Increment move count
        playerStats.moveCount++;
        
        // First Stone - Place your first stone
        if (playerStats.moveCount == 1) {
            unlockAchievement(gameId, playerId.id(), "FIRST_STONE");
        }

        // Stone Capturer - First capture
        if (capturedStones > 0) {
            playerStats.totalCaptures += capturedStones;
            
            if (playerStats.totalCaptures == 1) {
                unlockAchievement(gameId, playerId.id(), "STONE_CAPTURER");
            }
            
            // Five Captures
            if (playerStats.totalCaptures >= 5 && !hasAchievement(gameId, playerId.id(), "FIVE_CAPTURES")) {
                unlockAchievement(gameId, playerId.id(), "FIVE_CAPTURES");
            }
            
            // Ten Captures
            if (playerStats.totalCaptures >= 10 && !hasAchievement(gameId, playerId.id(), "TEN_CAPTURES")) {
                unlockAchievement(gameId, playerId.id(), "TEN_CAPTURES");
            }
        }

        // Track corner placements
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

        // Track edge placements
        boolean isEdge = row == 0 || row == boardSize - 1 || col == 0 || col == boardSize - 1;
        if (isEdge) {
            playerStats.edgeStonesPlaced++;
            if (playerStats.edgeStonesPlaced >= 10) {
                unlockAchievement(gameId, playerId.id(), "EDGE_MASTER");
            }
        }

        // Move count milestones
        if (playerStats.moveCount == 50) {
            unlockAchievement(gameId, playerId.id(), "FIFTY_MOVES");
        } else if (playerStats.moveCount >= 100) {
            unlockAchievement(gameId, playerId.id(), "HUNDRED_MOVES");
        }
    }

    /**
     * Check and award achievements after a pass
     */
    public void checkAfterPass(GoGame game, ProfileId playerId) {
        String gameId = game.getGameId().id();
        
        // Patient Player - Pass your turn
        unlockAchievement(gameId, playerId.id(), "PATIENT_PLAYER");
    }

    /**
     * Check and award achievements at game end
     */
    public void checkAtGameEnd(GoGame game, ProfileId winnerId, int winnerScore, int loserScore) {
        String gameId = game.getGameId().id();
        
        Map<ProfileId, GameStats> stats = gameStats.get(gameId);
        if (stats == null) {
            return;
        }

        if (winnerId != null) {
            // Victory - Win a Go game
            unlockAchievement(gameId, winnerId.id(), "VICTORY");

            // Dominant Victory - Win by 20 or more points
            int scoreDifference = Math.abs(winnerScore - loserScore);
            if (scoreDifference >= 20) {
                unlockAchievement(gameId, winnerId.id(), "DOMINANT_VICTORY");
            }
        }

        // Survivor and Strategic Mind - for all players
        for (Map.Entry<ProfileId, GameStats> entry : stats.entrySet()) {
            ProfileId playerId = entry.getKey();
            GameStats playerStats = entry.getValue();
            
            unlockAchievement(gameId, playerId.id(), "SURVIVOR");

            // Strategic Mind - Complete a game with at least 30 moves
            if (playerStats.moveCount >= 30) {
                unlockAchievement(gameId, playerId.id(), "STRATEGIC_MIND");
            }
        }
        
        // Clear stats after game ends
        clearGameAchievements(gameId);
    }

    /**
     * Unlock an achievement for a player
     */
    private void unlockAchievement(String gameId, String playerId, String achievementCode) {
        String key = gameId + ":" + playerId;

        playerAchievements.putIfAbsent(key, ConcurrentHashMap.newKeySet());
        Set<String> achievements = playerAchievements.get(key);

        if (achievements.add(achievementCode)) {
            logger.info("🏆 Achievement unlocked: {} for player {} in game {}", achievementCode, playerId, gameId);

            // Track as new achievement for frontend notification
            newAchievements.putIfAbsent(key, ConcurrentHashMap.newKeySet());
            newAchievements.get(key).add(achievementCode);

            // Send achievement via RabbitMQ (asynchronous)
            GameId platformGameId = gameRegistrationService.getPlatformGameId();
            if (platformGameId != null) {
                AchievementAcquiredEvent event = new AchievementAcquiredEvent(
                        playerId,
                        achievementCode,
                        platformGameId.id(),  // Use platform game ID
                        gameId                // Game instance ID
                );
                gameEventPublisher.publishAchievementAcquired(event);
            } else {
                logger.warn("⚠️ Cannot send achievement to platform: game not yet registered");
            }
        }
    }

    /**
     * Check if a player has a specific achievement
     */
    private boolean hasAchievement(String gameId, String playerId, String achievementCode) {
        String key = gameId + ":" + playerId;
        Set<String> achievements = playerAchievements.get(key);
        return achievements != null && achievements.contains(achievementCode);
    }

    /**
     * Get new achievements for a player in a game (to notify frontend)
     * Returns and clears the new achievements
     */
    public Map<String, Set<String>> getAndClearNewAchievements(String gameId) {
        Map<String, Set<String>> result = new ConcurrentHashMap<>();
        
        // Get all new achievements for this game
        newAchievements.entrySet().stream()
                .filter(entry -> entry.getKey().startsWith(gameId + ":"))
                .forEach(entry -> {
                    String playerId = entry.getKey().substring((gameId + ":").length());
                    result.put(playerId, Set.copyOf(entry.getValue()));
                });
        
        // Clear the new achievements after returning them
        newAchievements.entrySet().removeIf(entry -> entry.getKey().startsWith(gameId + ":"));
        
        return result;
    }

    /**
     * Clear achievements for a game (cleanup after game ends)
     */
    public void clearGameAchievements(String gameId) {
        playerAchievements.keySet().removeIf(key -> key.startsWith(gameId + ":"));
        newAchievements.keySet().removeIf(key -> key.startsWith(gameId + ":"));
        gameStats.remove(gameId);
    }
    
    /**
     * Inner class to track player statistics for achievements
     */
    private static class GameStats {
        int moveCount = 0;
        int totalCaptures = 0;
        int cornersPlaced = 0;
        int edgeStonesPlaced = 0;
    }
}
