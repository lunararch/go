package be.kdg.ip3.go.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("GameId Domain Tests")
class GameIdDomainTest {

    @Nested
    @DisplayName("Creation")
    class CreationTests {

        @Test
        @DisplayName("should create GameId with valid id")
        void shouldCreateGameIdWithValidId() {
            // When
            GameId gameId = GameId.of("test-game-123");

            // Then
            assertEquals("test-game-123", gameId.id());
        }

        @Test
        @DisplayName("should generate unique GameIds")
        void shouldGenerateUniqueGameIds() {
            // When
            GameId gameId1 = GameId.generate();
            GameId gameId2 = GameId.generate();

            // Then
            assertNotEquals(gameId1, gameId2);
            assertNotEquals(gameId1.id(), gameId2.id());
        }

        @Test
        @DisplayName("should reject null id")
        void shouldRejectNullId() {
            // When/Then
            assertThrows(
                    IllegalArgumentException.class,
                    () -> GameId.of(null)
            );
        }

        @Test
        @DisplayName("should reject blank id")
        void shouldRejectBlankId() {
            // When/Then
            assertThrows(
                    IllegalArgumentException.class,
                    () -> GameId.of("")
            );
            assertThrows(
                    IllegalArgumentException.class,
                    () -> GameId.of("   ")
            );
        }
    }

    @Nested
    @DisplayName("Equality")
    class EqualityTests {

        @Test
        @DisplayName("should be equal for same id")
        void shouldBeEqualForSameId() {
            // Given
            GameId gameId1 = GameId.of("test-123");
            GameId gameId2 = GameId.of("test-123");

            // Then
            assertEquals(gameId1, gameId2);
            assertEquals(gameId1.hashCode(), gameId2.hashCode());
        }

        @Test
        @DisplayName("should not be equal for different ids")
        void shouldNotBeEqualForDifferentIds() {
            // Given
            GameId gameId1 = GameId.of("test-123");
            GameId gameId2 = GameId.of("test-456");

            // Then
            assertNotEquals(gameId1, gameId2);
        }
    }

    @Nested
    @DisplayName("String Representation")
    class ToStringTests {

        @Test
        @DisplayName("should return id as string representation")
        void shouldReturnIdAsStringRepresentation() {
            // Given
            GameId gameId = GameId.of("my-game-id");

            // Then
            assertEquals("my-game-id", gameId.toString());
        }
    }
}
