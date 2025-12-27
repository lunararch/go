package be.kdg.ip3.go.shared;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ProfileId Domain Tests")
class ProfileIdDomainTest {

    @Nested
    @DisplayName("Creation")
    class CreationTests {

        @Test
        @DisplayName("should create ProfileId with valid id")
        void shouldCreateProfileIdWithValidId() {
            // When
            ProfileId profileId = ProfileId.of("player-123");

            // Then
            assertEquals("player-123", profileId.id());
        }

        @Test
        @DisplayName("should generate unique ProfileIds")
        void shouldGenerateUniqueProfileIds() {
            // When
            ProfileId profileId1 = ProfileId.generate();
            ProfileId profileId2 = ProfileId.generate();

            // Then
            assertNotEquals(profileId1, profileId2);
            assertNotEquals(profileId1.id(), profileId2.id());
        }

        @Test
        @DisplayName("should reject null id")
        void shouldRejectNullId() {
            // When/Then
            assertThrows(
                    IllegalArgumentException.class,
                    () -> ProfileId.of(null)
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
            ProfileId profileId1 = ProfileId.of("player-123");
            ProfileId profileId2 = ProfileId.of("player-123");

            // Then
            assertEquals(profileId1, profileId2);
            assertEquals(profileId1.hashCode(), profileId2.hashCode());
        }

        @Test
        @DisplayName("should not be equal for different ids")
        void shouldNotBeEqualForDifferentIds() {
            // Given
            ProfileId profileId1 = ProfileId.of("player-123");
            ProfileId profileId2 = ProfileId.of("player-456");

            // Then
            assertNotEquals(profileId1, profileId2);
        }

        @Test
        @DisplayName("should not be equal to null")
        void shouldNotBeEqualToNull() {
            // Given
            ProfileId profileId = ProfileId.of("player-123");

            // Then
            assertNotEquals(null, profileId);
        }

        @Test
        @DisplayName("should not be equal to different type")
        void shouldNotBeEqualToDifferentType() {
            // Given
            ProfileId profileId = ProfileId.of("player-123");

            // Then
            assertNotEquals("player-123", profileId);
        }
    }
}
