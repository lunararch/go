package be.kdg.ip3.go.infrastructure.cache;

import be.kdg.ip3.go.domain.GameId;
import be.kdg.ip3.go.domain.GoGame;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Duration;
import java.util.Map;

import static be.kdg.ip3.go.testutil.TestDataBuilder.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("GameCacheService Unit Tests")
class GameCacheServiceUnitTest {

    private GameCacheService cacheService;

    @Mock
    private RedisTemplate<String, Object> redisTemplate;

    @Mock
    private ValueOperations<String, Object> valueOperations;

    @Mock
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        cacheService = new GameCacheService(redisTemplate, objectMapper);
    }

    @Nested
    @DisplayName("Cache Game")
    class CacheGameTests {

        @Test
        @DisplayName("should cache game with correct key prefix")
        void shouldCacheGameWithCorrectKeyPrefix() {
            // Given
            GameId gameId = aGameId();
            GoGame game = aGoGame().withGameId(gameId).build();

            // When
            cacheService.cacheGame(game);

            // Then
            String expectedKey = "go:game:" + gameId.id();
            verify(valueOperations).set(eq(expectedKey), any(Map.class), any(Duration.class));
        }

        @Test
        @DisplayName("should cache game with 2 hour TTL")
        void shouldCacheGameWith2HourTTL() {
            // Given
            GoGame game = aGoGame().build();

            // When
            cacheService.cacheGame(game);

            // Then
            ArgumentCaptor<Duration> durationCaptor = ArgumentCaptor.forClass(Duration.class);
            verify(valueOperations).set(any(String.class), any(Map.class), durationCaptor.capture());
            assertEquals(Duration.ofHours(2), durationCaptor.getValue());
        }

        @Test
        @DisplayName("should convert game to map for caching")
        void shouldConvertGameToMap() {
            // Given
            GoGame game = aGoGame().withSmallBoard().build();

            // When
            cacheService.cacheGame(game);

            // Then
            @SuppressWarnings("unchecked")
            ArgumentCaptor<Map<String, Object>> mapCaptor = ArgumentCaptor.forClass(Map.class);
            verify(valueOperations).set(any(String.class), mapCaptor.capture(), any(Duration.class));
            
            Map<String, Object> cachedData = mapCaptor.getValue();
            assertEquals(game.getGameId().id(), cachedData.get("gameId"));
            assertEquals(game.getBoardSize(), cachedData.get("boardSize"));
            assertEquals(game.getStatus().name(), cachedData.get("status"));
            assertEquals(game.getCurrentPlayer().name(), cachedData.get("currentPlayer"));
        }

        @Test
        @DisplayName("should handle caching errors gracefully")
        void shouldHandleCachingErrorsGracefully() {
            // Given
            GoGame game = aGoGame().build();
            doThrow(new RuntimeException("Redis error")).when(valueOperations)
                    .set(any(String.class), any(), any(Duration.class));

            // When/Then
            assertDoesNotThrow(() -> cacheService.cacheGame(game));
        }
    }

    @Nested
    @DisplayName("Get Cached Game")
    class GetCachedGameTests {

        @Test
        @DisplayName("should retrieve cached game data by game ID")
        void shouldRetrieveCachedGameData() {
            // Given
            GameId gameId = aGameId();
            Map<String, Object> cachedData = Map.of(
                    "gameId", gameId.id(),
                    "boardSize", 9,
                    "status", "IN_PROGRESS"
            );
            when(valueOperations.get("go:game:" + gameId.id())).thenReturn(cachedData);

            // When
            Map<String, Object> result = cacheService.getCachedGame(gameId);

            // Then
            assertNotNull(result);
            assertEquals(gameId.id(), result.get("gameId"));
        }

        @Test
        @DisplayName("should return null when game not in cache")
        void shouldReturnNullWhenGameNotInCache() {
            // Given
            GameId gameId = aGameId();
            when(valueOperations.get("go:game:" + gameId.id())).thenReturn(null);

            // When
            Map<String, Object> result = cacheService.getCachedGame(gameId);

            // Then
            assertNull(result);
        }

        @Test
        @DisplayName("should handle retrieval errors gracefully")
        void shouldHandleRetrievalErrorsGracefully() {
            // Given
            GameId gameId = aGameId();
            when(valueOperations.get(any(String.class))).thenThrow(new RuntimeException("Redis error"));

            // When
            Map<String, Object> result = cacheService.getCachedGame(gameId);

            // Then
            assertNull(result);
        }
    }

    @Nested
    @DisplayName("Evict Game")
    class EvictGameTests {

        @Test
        @DisplayName("should delete game from cache")
        void shouldDeleteGameFromCache() {
            // Given
            GameId gameId = aGameId();

            // When
            cacheService.evictGame(gameId);

            // Then
            verify(redisTemplate).delete("go:game:" + gameId.id());
        }

        @Test
        @DisplayName("should handle eviction errors gracefully")
        void shouldHandleEvictionErrorsGracefully() {
            // Given
            GameId gameId = aGameId();
            when(redisTemplate.delete(any(String.class))).thenThrow(new RuntimeException("Redis error"));

            // When/Then
            assertDoesNotThrow(() -> cacheService.evictGame(gameId));
        }
    }
}
