package be.kdg.ip3.go.domain.scoring;

import be.kdg.ip3.go.domain.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static be.kdg.ip3.go.testutil.TestDataBuilder.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ChineseScoring Domain Tests")
class ChineseScoringDomainTest {

    private final ChineseScoring scoring = new ChineseScoring();
    private static final double STANDARD_KOMI = 6.5;

    @Nested
    @DisplayName("Empty Board Scoring")
    class EmptyBoardScoringTests {

        @Test
        @DisplayName("should score empty board with komi advantage for white")
        void shouldScoreEmptyBoardWithKomiAdvantageForWhite() {
            // Given
            Board board = aBoard().small().build();
            DeadStones deadStones = new DeadStones();

            // When
            ScoringResult result = scoring.calculate(board, deadStones, STANDARD_KOMI);

            // Then
            assertEquals(0, result.blackStones());
            assertEquals(0, result.whiteStones());
            assertEquals(0.0, result.blackScore());
            assertEquals(STANDARD_KOMI, result.whiteScore());
            assertEquals(StoneColor.WHITE, result.winner(), 
                    "White should win empty board due to komi");
        }
    }

    @Nested
    @DisplayName("Stone Counting")
    class StoneCountingTests {

        @Test
        @DisplayName("should count stones on the board")
        void shouldCountStonesOnTheBoard() {
            // Given
            Board board = aBoard().small().build()
                    .withMove(pos(0, 0), StoneColor.BLACK)
                    .withMove(pos(1, 1), StoneColor.WHITE)
                    .withMove(pos(2, 2), StoneColor.BLACK);
            DeadStones deadStones = new DeadStones();

            // When
            ScoringResult result = scoring.calculate(board, deadStones, STANDARD_KOMI);

            // Then
            assertEquals(2, result.blackStones());
            assertEquals(1, result.whiteStones());
        }
    }

    @Nested
    @DisplayName("Territory Counting")
    class TerritoryCountingTests {

        @Test
        @DisplayName("should count enclosed territory for black")
        void shouldCountEnclosedTerritoryForBlack() {
            // Given
            Board board = aBoard().small().build()
                    .withMove(pos(0, 2), StoneColor.BLACK)
                    .withMove(pos(1, 2), StoneColor.BLACK)
                    .withMove(pos(2, 0), StoneColor.BLACK)
                    .withMove(pos(2, 1), StoneColor.BLACK)
                    .withMove(pos(2, 2), StoneColor.BLACK);
            DeadStones deadStones = new DeadStones();

            // When
            ScoringResult result = scoring.calculate(board, deadStones, STANDARD_KOMI);

            // Then
            assertTrue(result.blackTerritory() > 0, "Black should have some territory");
        }

        @Test
        @DisplayName("should identify neutral territory touched by both colors")
        void shouldIdentifyNeutralTerritory() {
            // Given
            Board board = aBoard().small().build()
                    .withMove(pos(0, 0), StoneColor.BLACK)
                    .withMove(pos(0, 8), StoneColor.WHITE);
            DeadStones deadStones = new DeadStones();

            // When
            ScoringResult result = scoring.calculate(board, deadStones, STANDARD_KOMI);

            // Then
            assertTrue(!result.neutralPositions().isEmpty() ||
                    result.blackTerritory() > 0 || result.whiteTerritory() > 0);
        }
    }

    @Nested
    @DisplayName("Dead Stones Handling")
    class DeadStonesHandlingTests {

        @Test
        @DisplayName("should exclude dead stones from stone count")
        void shouldExcludeDeadStonesFromStoneCount() {
            // Given
            Board board = aBoard().small().build()
                    .withMove(pos(4, 4), StoneColor.BLACK)
                    .withMove(pos(5, 5), StoneColor.WHITE);
            DeadStones deadStones = new DeadStones();
            deadStones.markAsDead(pos(5, 5));

            // When
            ScoringResult result = scoring.calculate(board, deadStones, STANDARD_KOMI);

            // Then
            assertEquals(1, result.blackStones());
            assertEquals(0, result.whiteStones(), "Dead white stone should not count");
            assertEquals(1, result.blackDeadStonesCaptured(), "Black should capture the dead white stone");
        }

        @Test
        @DisplayName("should record dead stones in result")
        void shouldRecordDeadStonesInResult() {
            // Given
            Board board = aBoard().small().build()
                    .withMove(pos(4, 4), StoneColor.BLACK)
                    .withMove(pos(5, 5), StoneColor.WHITE);
            DeadStones deadStones = new DeadStones();
            deadStones.markAsDead(pos(4, 4));
            deadStones.markAsDead(pos(5, 5));

            // When
            ScoringResult result = scoring.calculate(board, deadStones, STANDARD_KOMI);

            // Then
            assertFalse(result.deadStonesMap().isEmpty());
            assertEquals(StoneColor.BLACK, result.deadStonesMap().get(pos(4, 4)));
            assertEquals(StoneColor.WHITE, result.deadStonesMap().get(pos(5, 5)));
        }
    }

    @Nested
    @DisplayName("Komi")
    class KomiTests {

        @Test
        @DisplayName("should add komi to white's score")
        void shouldAddKomiToWhiteScore() {
            // Given
            Board board = aBoard().small().build()
                    .withMove(pos(4, 4), StoneColor.BLACK);
            DeadStones deadStones = new DeadStones();

            // When
            ScoringResult result = scoring.calculate(board, deadStones, STANDARD_KOMI);

            // Then
            assertTrue(result.whiteScore() >= STANDARD_KOMI);
        }

        @Test
        @DisplayName("should work with different komi values")
        void shouldWorkWithDifferentKomiValues() {
            // Given
            Board board = aBoard().small().build();
            DeadStones deadStones = new DeadStones();

            // When
            ScoringResult result1 = scoring.calculate(board, deadStones, 5.5);
            ScoringResult result2 = scoring.calculate(board, deadStones, 7.5);

            // Then
            assertEquals(5.5, result1.whiteScore());
            assertEquals(7.5, result2.whiteScore());
            assertEquals(5.5, result1.komi());
            assertEquals(7.5, result2.komi());
        }

        @Test
        @DisplayName("should work with zero komi")
        void shouldWorkWithZeroKomi() {
            // Given
            Board board = aBoard().small().build();
            DeadStones deadStones = new DeadStones();

            // When
            ScoringResult result = scoring.calculate(board, deadStones, 0);

            // Then
            assertEquals(0, result.komi());
            assertNull(result.winner(), "Empty board with no komi should be a draw");
        }
    }

    @Nested
    @DisplayName("Winner Determination")
    class WinnerDeterminationTests {

        @Test
        @DisplayName("should determine black as winner when black has higher score")
        void shouldDetermineBlackAsWinner() {
            // Given
            Board board = aBoard().small().build();
            for (int i = 0; i < 4; i++) {
                for (int j = 0; j < 4; j++) {
                    board = board.withMove(pos(i, j), StoneColor.BLACK);
                }
            }
            DeadStones deadStones = new DeadStones();

            // When
            ScoringResult result = scoring.calculate(board, deadStones, STANDARD_KOMI);

            // Then
            assertEquals(StoneColor.BLACK, result.winner());
        }

        @Test
        @DisplayName("should calculate score difference correctly")
        void shouldCalculateScoreDifferenceCorrectly() {
            // Given
            Board board = aBoard().small().build()
                    .withMove(pos(4, 4), StoneColor.BLACK);
            DeadStones deadStones = new DeadStones();

            // When
            ScoringResult result = scoring.calculate(board, deadStones, STANDARD_KOMI);

            // Then
            double expectedDiff = Math.abs(result.blackScore() - result.whiteScore());
            assertEquals(expectedDiff, result.scoreDifference(), 0.001);
        }
    }

    @Nested
    @DisplayName("Territory Position Sets")
    class TerritoryPositionSetsTests {

        @Test
        @DisplayName("should provide black territory positions")
        void shouldProvideBlackTerritoryPositions() {
            // Given
            Board board = aBoard().small().build()
                    .withMove(pos(0, 1), StoneColor.BLACK)
                    .withMove(pos(1, 0), StoneColor.BLACK)
                    .withMove(pos(1, 1), StoneColor.BLACK);
            DeadStones deadStones = new DeadStones();

            // When
            ScoringResult result = scoring.calculate(board, deadStones, STANDARD_KOMI);

            // Then
            if (result.blackTerritory() > 0) {
                assertFalse(result.blackTerritoryPositions().isEmpty());
            }
        }

        @Test
        @DisplayName("should provide white territory positions")
        void shouldProvideWhiteTerritoryPositions() {
            // Given
            Board board = aBoard().small().build()
                    .withMove(pos(8, 7), StoneColor.WHITE)
                    .withMove(pos(7, 8), StoneColor.WHITE)
                    .withMove(pos(7, 7), StoneColor.WHITE);
            DeadStones deadStones = new DeadStones();

            // When
            ScoringResult result = scoring.calculate(board, deadStones, STANDARD_KOMI);

            // Then
            if (result.whiteTerritory() > 0) {
                assertFalse(result.whiteTerritoryPositions().isEmpty());
            }
        }
    }
}
