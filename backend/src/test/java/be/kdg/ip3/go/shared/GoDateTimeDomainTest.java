package be.kdg.ip3.go.shared;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("GoDateTime Domain Tests")
class GoDateTimeDomainTest {

    @Nested
    @DisplayName("Creation")
    class CreationTests {

        @Test
        @DisplayName("should create GoDateTime with LocalDateTime")
        void shouldCreateGoDateTimeWithLocalDateTime() {
            // Given
            LocalDateTime now = LocalDateTime.now();
            
            // When
            GoDateTime goDateTime = GoDateTime.of(now);

            // Then
            assertEquals(now, goDateTime.dateTime());
        }

        @Test
        @DisplayName("should create GoDateTime for current time")
        void shouldCreateGoDateTimeForCurrentTime() {
            // When
            GoDateTime before = GoDateTime.now();
            GoDateTime after = GoDateTime.now();

            // Then
            assertNotNull(before.dateTime());
            assertNotNull(after.dateTime());
            assertFalse(GoDateTime.isAfter(before, after));
        }

        @Test
        @DisplayName("should create GoDateTime for specific zone")
        void shouldCreateGoDateTimeForSpecificZone() {
            // When
            GoDateTime goDateTime = GoDateTime.now(ZoneId.of("UTC"));

            // Then
            assertNotNull(goDateTime.dateTime());
        }

        @Test
        @DisplayName("should reject null dateTime")
        void shouldRejectNullDateTime() {
            // When/Then
            assertThrows(
                    IllegalArgumentException.class,
                    () -> GoDateTime.of(null)
            );
        }
    }

    @Nested
    @DisplayName("Time Manipulation")
    class TimeManipulationTests {

        @Test
        @DisplayName("should add seconds to datetime")
        void shouldAddSecondsToDatetime() {
            // Given
            LocalDateTime base = LocalDateTime.of(2025, 1, 1, 12, 0, 0);
            GoDateTime goDateTime = GoDateTime.of(base);

            // When
            GoDateTime result = GoDateTime.addSeconds(goDateTime, 30);

            // Then
            assertEquals(LocalDateTime.of(2025, 1, 1, 12, 0, 30), result.dateTime());
        }

        @Test
        @DisplayName("should add minutes to datetime")
        void shouldAddMinutesToDatetime() {
            // Given
            LocalDateTime base = LocalDateTime.of(2025, 1, 1, 12, 0, 0);
            GoDateTime goDateTime = GoDateTime.of(base);

            // When
            GoDateTime result = GoDateTime.addMinutes(goDateTime, 15);

            // Then
            assertEquals(LocalDateTime.of(2025, 1, 1, 12, 15, 0), result.dateTime());
        }

        @Test
        @DisplayName("should handle negative values")
        void shouldHandleNegativeValues() {
            // Given
            LocalDateTime base = LocalDateTime.of(2025, 1, 1, 12, 30, 0);
            GoDateTime goDateTime = GoDateTime.of(base);

            // When
            GoDateTime result = GoDateTime.addMinutes(goDateTime, -15);

            // Then
            assertEquals(LocalDateTime.of(2025, 1, 1, 12, 15, 0), result.dateTime());
        }
    }

    @Nested
    @DisplayName("Comparison")
    class ComparisonTests {

        @Test
        @DisplayName("should detect when first is after second")
        void shouldDetectWhenFirstIsAfterSecond() {
            // Given
            GoDateTime earlier = GoDateTime.of(LocalDateTime.of(2025, 1, 1, 12, 0, 0));
            GoDateTime later = GoDateTime.of(LocalDateTime.of(2025, 1, 1, 13, 0, 0));

            // Then
            assertTrue(GoDateTime.isAfter(later, earlier));
            assertFalse(GoDateTime.isAfter(earlier, later));
        }

        @Test
        @DisplayName("should detect when first is before second")
        void shouldDetectWhenFirstIsBeforeSecond() {
            // Given
            GoDateTime earlier = GoDateTime.of(LocalDateTime.of(2025, 1, 1, 12, 0, 0));
            GoDateTime later = GoDateTime.of(LocalDateTime.of(2025, 1, 1, 13, 0, 0));

            // Then
            assertTrue(GoDateTime.isBefore(earlier, later));
            assertFalse(GoDateTime.isBefore(later, earlier));
        }

        @Test
        @DisplayName("should handle equal times")
        void shouldHandleEqualTimes() {
            // Given
            LocalDateTime time = LocalDateTime.of(2025, 1, 1, 12, 0, 0);
            GoDateTime dt1 = GoDateTime.of(time);
            GoDateTime dt2 = GoDateTime.of(time);

            // Then
            assertFalse(GoDateTime.isAfter(dt1, dt2));
            assertFalse(GoDateTime.isBefore(dt1, dt2));
        }
    }

    @Nested
    @DisplayName("Equality")
    class EqualityTests {

        @Test
        @DisplayName("should be equal for same datetime")
        void shouldBeEqualForSameDatetime() {
            // Given
            LocalDateTime time = LocalDateTime.of(2025, 1, 1, 12, 0, 0);
            GoDateTime dt1 = GoDateTime.of(time);
            GoDateTime dt2 = GoDateTime.of(time);

            // Then
            assertEquals(dt1, dt2);
            assertEquals(dt1.hashCode(), dt2.hashCode());
        }

        @Test
        @DisplayName("should not be equal for different datetimes")
        void shouldNotBeEqualForDifferentDatetimes() {
            // Given
            GoDateTime dt1 = GoDateTime.of(LocalDateTime.of(2025, 1, 1, 12, 0, 0));
            GoDateTime dt2 = GoDateTime.of(LocalDateTime.of(2025, 1, 1, 13, 0, 0));

            // Then
            assertNotEquals(dt1, dt2);
        }
    }
}
