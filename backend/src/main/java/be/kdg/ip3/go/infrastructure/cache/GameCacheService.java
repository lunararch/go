package be.kdg.ip3.go.infrastructure.cache;

import be.kdg.ip3.go.domain.GameId;
import be.kdg.ip3.go.domain.GoGame;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

@Service
public class GameCacheService {
    
    private static final Logger log = LoggerFactory.getLogger(GameCacheService.class);
    private static final String CACHE_KEY_PREFIX = "go:game:";
    private static final Duration CACHE_TTL = Duration.ofHours(2);

    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    public GameCacheService(RedisTemplate<String, Object> redisTemplate, ObjectMapper objectMapper) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    public void cacheGame(GoGame game) {
        try {
            String key = getCacheKey(game.getGameId());
            Map<String, Object> gameData = convertToMap(game);
            redisTemplate.opsForValue().set(key, gameData, CACHE_TTL);
            log.debug("Cached game {} in Redis", game.getGameId().id());
        } catch (Exception e) {
            log.error("Error caching game {}", game.getGameId().id(), e);
        }
    }

    public Map<String, Object> getCachedGame(GameId gameId) {
        try {
            String key = getCacheKey(gameId);
            Object cached = redisTemplate.opsForValue().get(key);
            if (cached instanceof Map) {
                return (Map<String, Object>) cached;
            }
        } catch (Exception e) {
            log.error("Error retrieving cached game {}", gameId.id(), e);
        }
        return null;
    }

    public void evictGame(GameId gameId) {
        try {
            String key = getCacheKey(gameId);
            redisTemplate.delete(key);
            log.debug("Evicted game {} from Redis", gameId.id());
        } catch (Exception e) {
            log.error("Error evicting game {}", gameId.id(), e);
        }
    }

    private String getCacheKey(GameId gameId) {
        return CACHE_KEY_PREFIX + gameId.id();
    }

    private Map<String, Object> convertToMap(GoGame game) {
        Map<String, Object> data = new HashMap<>();
        data.put("gameId", game.getGameId().id());
        data.put("boardData", game.getBoard().toStringArray());
        data.put("boardSize", game.getBoardSize());
        data.put("currentPlayer", game.getCurrentPlayer().name());
        data.put("status", game.getStatus().name());
        data.put("blackPlayerId", game.getBlackPlayerId());
        data.put("whitePlayerId", game.getWhitePlayerId());
        data.put("consecutivePasses", game.getConsecutivePasses());
        data.put("blackCaptures", game.getBlackCaptures());
        data.put("whiteCaptures", game.getWhiteCaptures());
        data.put("komi", game.getKomi());
        data.put("timeControlMinutes", game.getTimeControlMinutes());
        data.put("lastUpdatedAt", game.getLastUpdatedAt().toString());
        if (game.getEndedAt() != null) {
            data.put("endedAt", game.getEndedAt().toString());
        }

        data.put("deadStones", game.getDeadStones().getDeadPositions().stream()
                .map(pos -> Map.of("row", pos.row(), "col", pos.col()))
                .toList());
        data.put("blackPlayerConfirmed", game.isBlackPlayerConfirmedDeadStones());
        data.put("whitePlayerConfirmed", game.isWhitePlayerConfirmedDeadStones());
        data.put("bothPlayersReady", game.areBothPlayersReady());
        return data;
    }
}
