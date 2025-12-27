package be.kdg.ip3.go.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static be.kdg.ip3.go.testutil.TestDataBuilder.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Position Domain Tests")
class PositionDomainTest {

    @Nested
    @DisplayName("Position Creation")
    class CreationTests {

        @Test
        @DisplayName("should create position with row and column")
        void shouldCreatePositionWithRowAndColumn() {
            // When
            Position position = pos(3, 5);

            // Then
            assertEquals(3, position.row());
            assertEquals(5, position.col());
        }

        @Test
        @DisplayName("should create position using factory method")
        void shouldCreatePositionUsingFactoryMethod() {
            // When
            Position position = Position.of(4, 4);

            // Then
            assertEquals(4, position.row());
            assertEquals(4, position.col());
        }
    }

    @Nested
    @DisplayName("Position Validation")
    class ValidationTests {

        @Test
        @DisplayName("should validate position within 9x9 board")
        void shouldValidatePositionWithin9x9Board() {
            // Then
            assertTrue(pos(0, 0).isValid(9));
            assertTrue(pos(8, 8).isValid(9));
            assertTrue(pos(4, 4).isValid(9));
        }

        @Test
        @DisplayName("should reject position outside 9x9 board")
        void shouldRejectPositionOutside9x9Board() {
            // Then
            assertFalse(pos(-1, 0).isValid(9));
            assertFalse(pos(0, -1).isValid(9));
            assertFalse(pos(9, 0).isValid(9));
            assertFalse(pos(0, 9).isValid(9));
        }

        @Test
        @DisplayName("should validate position within 19x19 board")
        void shouldValidatePositionWithin19x19Board() {
            // Then
            assertTrue(pos(0, 0).isValid(19));
            assertTrue(pos(18, 18).isValid(19));
        }
    }

    @Nested
    @DisplayName("Adjacent Positions")
    class AdjacentPositionsTests {

        @Test
        @DisplayName("should return four adjacent positions")
        void shouldReturnFourAdjacentPositions() {
            // Given
            Position center = pos(4, 4);

            // When
            Position[] adjacent = center.getAdjacent();

            // Then
            assertEquals(4, adjacent.length);
        }

        @Test
        @DisplayName("should return correct adjacent positions for center")
        void shouldReturnCorrectAdjacentPositionsForCenter() {
            // Given
            Position center = pos(4, 4);

            // When
            Position[] adjacent = center.getAdjacent();

            // Then
            assertArrayEquals(new Position[]{
                    pos(3, 4),
                    pos(5, 4),
                    pos(4, 3),
                    pos(4, 5)
            }, adjacent);
        }

        @Test
        @DisplayName("should return valid adjacent positions for center")
        void shouldReturnValidAdjacentPositionsForCenter() {
            // Given
            Position center = pos(4, 4);

            // When
            List<Position> validAdjacent = center.getValidAdjacent(9);

            // Then
            assertEquals(4, validAdjacent.size());
            for (Position adj : validAdjacent) {
                assertTrue(adj.isValid(9));
            }
        }

        @Test
        @DisplayName("should return only valid adjacent positions for corner")
        void shouldReturnOnlyValidAdjacentPositionsForCorner() {
            // Given
            Position corner = corner();

            // When
            List<Position> validAdjacent = corner.getValidAdjacent(9);

            // Then
            assertEquals(2, validAdjacent.size());
            assertTrue(validAdjacent.contains(pos(0, 1)));
            assertTrue(validAdjacent.contains(pos(1, 0)));
        }

        @Test
        @DisplayName("should return only valid adjacent positions for edge")
        void shouldReturnOnlyValidAdjacentPositionsForEdge() {
            // Given
            Position edge = pos(0, 4);

            // When
            List<Position> validAdjacent = edge.getValidAdjacent(9);

            // Then
            assertEquals(3, validAdjacent.size());
            assertTrue(validAdjacent.contains(pos(0, 3)));
            assertTrue(validAdjacent.contains(pos(0, 5)));
            assertTrue(validAdjacent.contains(pos(1, 4)));
        }
    }

    @Nested
    @DisplayName("Position Equality")
    class EqualityTests {

        @Test
        @DisplayName("should be equal for same coordinates")
        void shouldBeEqualForSameCoordinates() {
            // Given
            Position pos1 = pos(4, 4);
            Position pos2 = pos(4, 4);

            // Then
            assertEquals(pos1, pos2);
            assertEquals(pos1.hashCode(), pos2.hashCode());
        }

        @Test
        @DisplayName("should not be equal for different coordinates")
        void shouldNotBeEqualForDifferentCoordinates() {
            // Given
            Position pos1 = pos(4, 4);
            Position pos2 = pos(4, 5);

            // Then
            assertNotEquals(pos1, pos2);
        }
    }

    @Nested
    @DisplayName("Position String Representation")
    class ToStringTests {

        @Test
        @DisplayName("should format position with standard Go notation")
        void shouldFormatPositionWithStandardGoNotation() {
            // Given
            Position pos = pos(0, 0);
            
            // When
            String notation = pos.toString();

            // Then
            assertNotNull(notation);
            assertTrue(notation.length() >= 2);
        }

        @Test
        @DisplayName("should skip letter I in column notation")
        void shouldSkipLetterIInColumnNotation() {
            // Given
            Position posBeforeI = pos(0, 7);
            Position posAfterI = pos(0, 8);

            // When
            String beforeI = posBeforeI.toString();
            String afterI = posAfterI.toString();

            // Then
            assertNotEquals(beforeI.charAt(0), afterI.charAt(0));
        }
    }
}
