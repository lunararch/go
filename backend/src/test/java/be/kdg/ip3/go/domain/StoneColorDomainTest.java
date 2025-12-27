package be.kdg.ip3.go.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("StoneColor Domain Tests")
class StoneColorDomainTest {

    @Nested
    @DisplayName("Stone Colors")
    class StoneColorsTests {

        @Test
        @DisplayName("should have BLACK, WHITE, and EMPTY values")
        void shouldHaveThreeValues() {
            // When
            StoneColor[] values = StoneColor.values();

            // Then
            assertEquals(3, values.length);
            assertNotNull(StoneColor.BLACK);
            assertNotNull(StoneColor.WHITE);
            assertNotNull(StoneColor.EMPTY);
        }
    }

    @Nested
    @DisplayName("Empty Check")
    class EmptyCheckTests {

        @Test
        @DisplayName("should return true for EMPTY")
        void shouldReturnTrueForEmpty() {
            // Then
            assertTrue(StoneColor.EMPTY.isEmpty());
        }

        @Test
        @DisplayName("should return false for BLACK")
        void shouldReturnFalseForBlack() {
            // Then
            assertFalse(StoneColor.BLACK.isEmpty());
        }

        @Test
        @DisplayName("should return false for WHITE")
        void shouldReturnFalseForWhite() {
            // Then
            assertFalse(StoneColor.WHITE.isEmpty());
        }
    }

    @Nested
    @DisplayName("Opposite Color")
    class OppositeColorTests {

        @Test
        @DisplayName("should return WHITE as opposite of BLACK")
        void shouldReturnWhiteAsOppositeOfBlack() {
            // Then
            assertEquals(StoneColor.WHITE, StoneColor.BLACK.opposite());
        }

        @Test
        @DisplayName("should return BLACK as opposite of WHITE")
        void shouldReturnBlackAsOppositeOfWhite() {
            // Then
            assertEquals(StoneColor.BLACK, StoneColor.WHITE.opposite());
        }

        @Test
        @DisplayName("should throw exception for opposite of EMPTY")
        void shouldThrowExceptionForOppositeOfEmpty() {
            // When/Then
            assertThrows(
                    IllegalStateException.class,
                    StoneColor.EMPTY::opposite
            );
        }

        @Test
        @DisplayName("should be symmetric - opposite of opposite is original")
        void shouldBeSymmetric() {
            // Then
            assertEquals(StoneColor.BLACK, StoneColor.BLACK.opposite().opposite());
            assertEquals(StoneColor.WHITE, StoneColor.WHITE.opposite().opposite());
        }
    }
}
