package be.kdg.ip3.go.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static be.kdg.ip3.go.testutil.TestDataBuilder.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Board Domain Tests")
class BoardDomainTest {

    @Nested
    @DisplayName("Board Creation")
    class BoardCreationTests {

        @Test
        @DisplayName("should create a 9x9 board")
        void shouldCreate9x9Board() {
            // When
            Board board = aBoard().small().build();

            // Then
            assertEquals(9, board.getSize());
            assertNotNull(board.getBoardHash());
        }

        @Test
        @DisplayName("should create a 13x13 board")
        void shouldCreate13x13Board() {
            // When
            Board board = aBoard().medium().build();

            // Then
            assertEquals(13, board.getSize());
        }

        @Test
        @DisplayName("should create a 19x19 board")
        void shouldCreate19x19Board() {
            // When
            Board board = aBoard().standard().build();

            // Then
            assertEquals(19, board.getSize());
        }

        @Test
        @DisplayName("should reject invalid board size")
        void shouldRejectInvalidBoardSize() {
            // When/Then
            assertThrows(IllegalArgumentException.class, () -> new Board(10));
            assertThrows(IllegalArgumentException.class, () -> new Board(5));
        }

        @Test
        @DisplayName("should initialize all positions as empty")
        void shouldInitializeAllPositionsAsEmpty() {
            // Given
            Board board = aBoard().small().build();

            // Then
            for (int row = 0; row < 9; row++) {
                for (int col = 0; col < 9; col++) {
                    assertEquals(StoneColor.EMPTY, board.getStoneAt(pos(row, col)));
                }
            }
        }
    }

    @Nested
    @DisplayName("Making Moves")
    class MakingMovesTests {

        @Test
        @DisplayName("should place a black stone on empty position")
        void shouldPlaceBlackStoneOnEmptyPosition() {
            // Given
            Board board = aBoard().small().build();

            // When
            Board newBoard = board.withMove(pos(4, 4), StoneColor.BLACK);

            // Then
            assertEquals(StoneColor.BLACK, newBoard.getStoneAt(pos(4, 4)));
            assertEquals(StoneColor.EMPTY, board.getStoneAt(pos(4, 4)), 
                    "Original board should be unchanged (immutable)");
        }

        @Test
        @DisplayName("should place a white stone on empty position")
        void shouldPlaceWhiteStoneOnEmptyPosition() {
            // Given
            Board board = aBoard().small().build();

            // When
            Board newBoard = board.withMove(center(9), StoneColor.WHITE);

            // Then
            assertEquals(StoneColor.WHITE, newBoard.getStoneAt(center(9)));
        }

        @Test
        @DisplayName("should reject move on occupied position")
        void shouldRejectMoveOnOccupiedPosition() {
            // Given
            Board board = aBoard().small().build()
                    .withMove(pos(4, 4), StoneColor.BLACK);

            // When/Then
            assertThrows(
                    IllegalStateException.class,
                    () -> board.withMove(pos(4, 4), StoneColor.WHITE)
            );
        }

        @Test
        @DisplayName("should reject move outside board boundaries")
        void shouldRejectMoveOutsideBoundaries() {
            // Given
            Board board = aBoard().small().build();

            // When/Then
            assertThrows(
                    IllegalArgumentException.class,
                    () -> board.withMove(pos(-1, 0), StoneColor.BLACK)
            );
            assertThrows(
                    IllegalArgumentException.class,
                    () -> board.withMove(pos(9, 0), StoneColor.BLACK)
            );
        }

        @Test
        @DisplayName("should reject placing empty stone")
        void shouldRejectPlacingEmptyStone() {
            // Given
            Board board = aBoard().small().build();

            // When/Then
            assertThrows(
                    IllegalArgumentException.class,
                    () -> board.withMove(pos(0, 0), StoneColor.EMPTY)
            );
        }

        @Test
        @DisplayName("should generate different hash after move")
        void shouldGenerateDifferentHashAfterMove() {
            // Given
            Board board = aBoard().small().build();
            String originalHash = board.getBoardHash();

            // When
            Board newBoard = board.withMove(pos(4, 4), StoneColor.BLACK);

            // Then
            assertNotEquals(originalHash, newBoard.getBoardHash());
        }
    }

    @Nested
    @DisplayName("Captures")
    class CaptureTests {

        @Test
        @DisplayName("should capture corner stone with no liberties")
        void shouldCaptureCornerStoneWithNoLiberties() {
            // Given/When
            Board board = aBoard().small().build()
                    .withMove(pos(0, 0), StoneColor.WHITE)
                    .withMove(pos(0, 1), StoneColor.BLACK)
                    .withMove(pos(1, 0), StoneColor.BLACK);

            // Then
            assertEquals(StoneColor.EMPTY, board.getStoneAt(pos(0, 0)), 
                    "White corner stone should be captured");
        }

        @Test
        @DisplayName("should capture edge stone with no liberties")
        void shouldCaptureEdgeStoneWithNoLiberties() {
            // Given/When
            Board board = aBoard().small().build()
                    .withMove(pos(0, 4), StoneColor.WHITE)
                    .withMove(pos(0, 3), StoneColor.BLACK)
                    .withMove(pos(0, 5), StoneColor.BLACK)
                    .withMove(pos(1, 4), StoneColor.BLACK);

            // Then
            assertEquals(StoneColor.EMPTY, board.getStoneAt(pos(0, 4)),
                    "White edge stone should be captured");
        }

        @Test
        @DisplayName("should capture center stone with no liberties")
        void shouldCaptureCenterStoneWithNoLiberties() {
            // Given/When
            Board board = aBoard().small().build()
                    .withMove(pos(4, 4), StoneColor.WHITE)
                    .withMove(pos(4, 3), StoneColor.BLACK)
                    .withMove(pos(4, 5), StoneColor.BLACK)
                    .withMove(pos(3, 4), StoneColor.BLACK)
                    .withMove(pos(5, 4), StoneColor.BLACK);

            // Then
            assertEquals(StoneColor.EMPTY, board.getStoneAt(pos(4, 4)),
                    "White center stone should be captured");
        }

        @Test
        @DisplayName("should capture entire group with no liberties")
        void shouldCaptureEntireGroupWithNoLiberties() {
            // Given/When
            Board board = aBoard().small().build()
                    .withMove(pos(1, 1), StoneColor.WHITE)
                    .withMove(pos(1, 0), StoneColor.BLACK)
                    .withMove(pos(1, 2), StoneColor.WHITE)
                    .withMove(pos(0, 1), StoneColor.BLACK)
                    .withMove(pos(0, 2), StoneColor.BLACK)
                    .withMove(pos(2, 1), StoneColor.BLACK)
                    .withMove(pos(2, 2), StoneColor.BLACK)
                    .withMove(pos(1, 3), StoneColor.BLACK);

            // Then
            assertEquals(StoneColor.EMPTY, board.getStoneAt(pos(1, 1)));
            assertEquals(StoneColor.EMPTY, board.getStoneAt(pos(1, 2)));
        }
    }

    @Nested
    @DisplayName("Suicide Prevention")
    class SuicidePreventionTests {

        @Test
        @DisplayName("should reject suicide move - single stone")
        void shouldRejectSuicideMoveSingleStone() {
            // Given
            Board board = aBoard().small().build()
                    .withMove(pos(0, 1), StoneColor.BLACK)
                    .withMove(pos(1, 0), StoneColor.BLACK);

            // When/Then
            assertThrows(
                    IllegalStateException.class,
                    () -> board.withMove(pos(0, 0), StoneColor.WHITE)
            );
        }

        @Test
        @DisplayName("should allow move that captures and gains liberties")
        void shouldAllowMoveThatCapturesAndGainsLiberties() {
            // Given
            Board board = aBoard().small().build()
                    .withMove(pos(0, 0), StoneColor.BLACK)
                    .withMove(pos(0, 1), StoneColor.WHITE)
                    .withMove(pos(1, 0), StoneColor.WHITE);

            // When
            Board finalBoard = board.withMove(pos(1, 1), StoneColor.WHITE);
            
            // Then
            assertEquals(StoneColor.EMPTY, finalBoard.getStoneAt(pos(0, 0)));
        }
    }

    @Nested
    @DisplayName("Group Detection")
    class GroupDetectionTests {

        @Test
        @DisplayName("should detect single stone group")
        void shouldDetectSingleStoneGroup() {
            // Given
            Board board = aBoard().small().build()
                    .withMove(pos(4, 4), StoneColor.BLACK);

            // When
            Group group = board.getGroup(pos(4, 4));

            // Then
            assertEquals(1, group.size());
            assertTrue(group.getStones().contains(pos(4, 4)));
        }

        @Test
        @DisplayName("should detect connected stones as single group")
        void shouldDetectConnectedStonesAsSingleGroup() {
            // Given
            Board board = aBoard().small().build()
                    .withMove(pos(4, 4), StoneColor.BLACK)
                    .withMove(pos(4, 5), StoneColor.BLACK)
                    .withMove(pos(4, 6), StoneColor.BLACK);

            // When
            Group group = board.getGroup(pos(4, 4));

            // Then
            assertEquals(3, group.size());
            assertTrue(group.getStones().contains(pos(4, 4)));
            assertTrue(group.getStones().contains(pos(4, 5)));
            assertTrue(group.getStones().contains(pos(4, 6)));
        }

        @Test
        @DisplayName("should return empty group for empty position")
        void shouldReturnEmptyGroupForEmptyPosition() {
            // Given
            Board board = aBoard().small().build();

            // When
            Group group = board.getGroup(pos(4, 4));

            // Then
            assertEquals(0, group.size());
        }

        @Test
        @DisplayName("should not connect diagonal stones")
        void shouldNotConnectDiagonalStones() {
            // Given
            Board board = aBoard().small().build()
                    .withMove(pos(4, 4), StoneColor.BLACK)
                    .withMove(pos(5, 5), StoneColor.BLACK);

            // When
            Group group1 = board.getGroup(pos(4, 4));
            Group group2 = board.getGroup(pos(5, 5));

            // Then
            assertEquals(1, group1.size());
            assertEquals(1, group2.size());
        }

        @Test
        @DisplayName("should not connect different colored stones")
        void shouldNotConnectDifferentColoredStones() {
            // Given
            Board board = aBoard().small().build()
                    .withMove(pos(4, 4), StoneColor.BLACK)
                    .withMove(pos(4, 5), StoneColor.WHITE);

            // When
            Group blackGroup = board.getGroup(pos(4, 4));
            Group whiteGroup = board.getGroup(pos(4, 5));

            // Then
            assertEquals(1, blackGroup.size());
            assertEquals(1, whiteGroup.size());
        }
    }

    @Nested
    @DisplayName("Board State")
    class BoardStateTests {

        @Test
        @DisplayName("should detect empty board is not full")
        void shouldDetectEmptyBoardIsNotFull() {
            // Given
            Board board = aBoard().small().build();
            
            // Then
            assertFalse(board.isFull(), "Empty board should not be full");
        }

        @Test
        @DisplayName("should detect partially filled board is not full")
        void shouldDetectPartiallyFilledBoardIsNotFull() {
            // Given
            Board board = aBoard().small().build()
                    .withMove(pos(0, 0), StoneColor.BLACK)
                    .withMove(pos(0, 2), StoneColor.WHITE)
                    .withMove(pos(2, 0), StoneColor.BLACK);
            
            // Then
            assertFalse(board.isFull(), "Partially filled board should not be full");
        }

        @Test
        @DisplayName("should convert board to string array")
        void shouldConvertBoardToStringArray() {
            // Given
            Board board = aBoard().small().build()
                    .withMove(pos(0, 0), StoneColor.BLACK)
                    .withMove(pos(0, 1), StoneColor.WHITE);

            // When
            String[][] stringArray = board.toStringArray();

            // Then
            assertEquals("BLACK", stringArray[0][0]);
            assertEquals("WHITE", stringArray[0][1]);
            assertEquals("EMPTY", stringArray[1][1]);
        }

        @Test
        @DisplayName("should reconstruct board from string array")
        void shouldReconstructBoardFromStringArray() {
            // Given
            String[][] data = new String[9][9];
            for (int row = 0; row < 9; row++) {
                for (int col = 0; col < 9; col++) {
                    data[row][col] = "EMPTY";
                }
            }
            data[4][4] = "BLACK";
            data[4][5] = "WHITE";

            // When
            Board board = Board.fromStringArray(data);

            // Then
            assertEquals(9, board.getSize());
            assertEquals(StoneColor.BLACK, board.getStoneAt(pos(4, 4)));
            assertEquals(StoneColor.WHITE, board.getStoneAt(pos(4, 5)));
        }

        @Test
        @DisplayName("should have consistent equals and hashCode")
        void shouldHaveConsistentEqualsAndHashCode() {
            // Given
            Board board1 = aBoard().small().build()
                    .withMove(pos(4, 4), StoneColor.BLACK);
            Board board2 = aBoard().small().build()
                    .withMove(pos(4, 4), StoneColor.BLACK);
            Board board3 = aBoard().small().build()
                    .withMove(pos(4, 5), StoneColor.BLACK);

            // Then
            assertEquals(board1, board2);
            assertEquals(board1.hashCode(), board2.hashCode());
            assertNotEquals(board1, board3);
        }
    }
}
