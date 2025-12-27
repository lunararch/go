package be.kdg.ip3.go.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static be.kdg.ip3.go.testutil.TestDataBuilder.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Group Domain Tests")
class GroupDomainTest {

    @Nested
    @DisplayName("Group Creation")
    class CreationTests {

        @Test
        @DisplayName("should create group with stones")
        void shouldCreateGroupWithStones() {
            // Given
            Set<Position> stones = Set.of(pos(4, 4), pos(4, 5));
            
            // When
            Group group = new Group(stones);

            // Then
            assertEquals(2, group.size());
            assertTrue(group.getStones().contains(pos(4, 4)));
            assertTrue(group.getStones().contains(pos(4, 5)));
        }

        @Test
        @DisplayName("should create empty group")
        void shouldCreateEmptyGroup() {
            // When
            Group group = new Group(Set.of());

            // Then
            assertEquals(0, group.size());
            assertTrue(group.getStones().isEmpty());
        }
    }

    @Nested
    @DisplayName("Liberties")
    class LibertiesTests {

        @Test
        @DisplayName("should count liberties for single center stone")
        void shouldCountLibertiesForSingleCenterStone() {
            // Given
            Board board = aBoard().small().build()
                    .withMove(pos(4, 4), StoneColor.BLACK);

            // When
            Group group = board.getGroup(pos(4, 4));
            Set<Position> liberties = group.getLiberties(board);

            // Then
            assertEquals(4, liberties.size());
            assertTrue(liberties.contains(pos(3, 4)));
            assertTrue(liberties.contains(pos(5, 4)));
            assertTrue(liberties.contains(pos(4, 3)));
            assertTrue(liberties.contains(pos(4, 5)));
        }

        @Test
        @DisplayName("should count liberties for corner stone")
        void shouldCountLibertiesForCornerStone() {
            // Given
            Board board = aBoard().small().build()
                    .withMove(pos(0, 0), StoneColor.BLACK);

            // When
            Group group = board.getGroup(pos(0, 0));
            Set<Position> liberties = group.getLiberties(board);

            // Then
            assertEquals(2, liberties.size());
        }

        @Test
        @DisplayName("should count liberties for edge stone")
        void shouldCountLibertiesForEdgeStone() {
            // Given
            Board board = aBoard().small().build()
                    .withMove(pos(0, 4), StoneColor.BLACK);

            // When
            Group group = board.getGroup(pos(0, 4));
            Set<Position> liberties = group.getLiberties(board);

            // Then
            assertEquals(3, liberties.size());
        }

        @Test
        @DisplayName("should share liberties in connected group")
        void shouldShareLibertiesInConnectedGroup() {
            // Given
            Board board = aBoard().small().build()
                    .withMove(pos(4, 4), StoneColor.BLACK)
                    .withMove(pos(4, 5), StoneColor.BLACK);

            // When
            Group group = board.getGroup(pos(4, 4));
            Set<Position> liberties = group.getLiberties(board);

            // Then
            assertEquals(6, liberties.size());
        }

        @Test
        @DisplayName("should reduce liberties when surrounded")
        void shouldReduceLibertiesWhenSurrounded() {
            // Given
            Board board = aBoard().small().build()
                    .withMove(pos(4, 4), StoneColor.BLACK)
                    .withMove(pos(4, 3), StoneColor.WHITE)
                    .withMove(pos(4, 5), StoneColor.WHITE);

            // When
            Group blackGroup = board.getGroup(pos(4, 4));
            Set<Position> liberties = blackGroup.getLiberties(board);

            // Then
            assertEquals(2, liberties.size());
        }
    }

    @Nested
    @DisplayName("Capture Detection")
    class CaptureDetectionTests {

        @Test
        @DisplayName("should not be captured with liberties remaining")
        void shouldNotBeCapturedWithLibertiesRemaining() {
            // Given
            Board board = aBoard().small().build()
                    .withMove(pos(4, 4), StoneColor.BLACK);

            // When
            Group group = board.getGroup(pos(4, 4));

            // Then
            assertFalse(group.isCaptured(board));
        }

        @Test
        @DisplayName("should detect captured group with no liberties")
        void shouldDetectCapturedGroupWithNoLiberties() {
            // Given
            Board board = aBoard().small().build()
                    .withMove(pos(0, 0), StoneColor.BLACK)
                    .withMove(pos(0, 1), StoneColor.WHITE)
                    .withMove(pos(1, 0), StoneColor.WHITE);

            // Then
            assertEquals(StoneColor.EMPTY, board.getStoneAt(pos(0, 0)),
                    "Stone should have been captured automatically");
        }
    }

    @Nested
    @DisplayName("Group Size")
    class GroupSizeTests {

        @Test
        @DisplayName("should return correct size for single stone")
        void shouldReturnCorrectSizeForSingleStone() {
            // Given
            Board board = aBoard().small().build()
                    .withMove(pos(4, 4), StoneColor.BLACK);

            // When
            Group group = board.getGroup(pos(4, 4));

            // Then
            assertEquals(1, group.size());
        }

        @Test
        @DisplayName("should return correct size for connected group")
        void shouldReturnCorrectSizeForConnectedGroup() {
            // Given
            Board board = aBoard().small().build()
                    .withMove(pos(4, 4), StoneColor.BLACK)
                    .withMove(pos(4, 5), StoneColor.BLACK)
                    .withMove(pos(4, 6), StoneColor.BLACK)
                    .withMove(pos(5, 5), StoneColor.BLACK);

            // When
            Group group = board.getGroup(pos(4, 4));

            // Then
            assertEquals(4, group.size());
        }
    }

    @Nested
    @DisplayName("Immutability")
    class ImmutabilityTests {

        @Test
        @DisplayName("should return defensive copy of stones")
        void shouldReturnDefensiveCopyOfStones() {
            // Given
            Set<Position> originalStones = Set.of(pos(4, 4), pos(4, 5));
            Group group = new Group(originalStones);

            // When
            Set<Position> returnedStones = group.getStones();

            // Then
            assertEquals(originalStones.size(), returnedStones.size());
            assertTrue(returnedStones.containsAll(originalStones));
        }
    }
}
