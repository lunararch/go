package be.kdg.ip3.go.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("GameStatus Domain Tests")
class GameStatusDomainTest {

    @Nested
    @DisplayName("Status Values")
    class StatusValuesTests {

        @Test
        @DisplayName("should have all expected status values")
        void shouldHaveAllExpectedStatusValues() {
            // When
            GameStatus[] values = GameStatus.values();

            // Then
            assertEquals(6, values.length);
            assertNotNull(GameStatus.IN_PROGRESS);
            assertNotNull(GameStatus.SCORING);
            assertNotNull(GameStatus.BLACK_WON);
            assertNotNull(GameStatus.WHITE_WON);
            assertNotNull(GameStatus.DRAW);
            assertNotNull(GameStatus.RESIGNED);
        }
    }

    @Nested
    @DisplayName("Finished Check")
    class FinishedCheckTests {

        @Test
        @DisplayName("should return false for IN_PROGRESS")
        void shouldReturnFalseForInProgress() {
            // Then
            assertFalse(GameStatus.IN_PROGRESS.isFinished());
        }

        @Test
        @DisplayName("should return false for SCORING")
        void shouldReturnFalseForScoring() {
            // Then
            assertFalse(GameStatus.SCORING.isFinished());
        }

        @Test
        @DisplayName("should return true for BLACK_WON")
        void shouldReturnTrueForBlackWon() {
            // Then
            assertTrue(GameStatus.BLACK_WON.isFinished());
        }

        @Test
        @DisplayName("should return true for WHITE_WON")
        void shouldReturnTrueForWhiteWon() {
            // Then
            assertTrue(GameStatus.WHITE_WON.isFinished());
        }

        @Test
        @DisplayName("should return true for DRAW")
        void shouldReturnTrueForDraw() {
            // Then
            assertTrue(GameStatus.DRAW.isFinished());
        }

        @Test
        @DisplayName("should return true for RESIGNED")
        void shouldReturnTrueForResigned() {
            // Then
            assertTrue(GameStatus.RESIGNED.isFinished());
        }
    }

    @Nested
    @DisplayName("Scoring Phase Check")
    class ScoringPhaseCheckTests {

        @Test
        @DisplayName("should return true only for SCORING")
        void shouldReturnTrueOnlyForScoring() {
            // Then
            assertTrue(GameStatus.SCORING.isInScoringPhase());

            assertFalse(GameStatus.IN_PROGRESS.isInScoringPhase());
            assertFalse(GameStatus.BLACK_WON.isInScoringPhase());
            assertFalse(GameStatus.WHITE_WON.isInScoringPhase());
            assertFalse(GameStatus.DRAW.isInScoringPhase());
            assertFalse(GameStatus.RESIGNED.isInScoringPhase());
        }
    }

    @Nested
    @DisplayName("Playable Check")
    class PlayableCheckTests {

        @Test
        @DisplayName("should return true only for IN_PROGRESS")
        void shouldReturnTrueOnlyForInProgress() {
            // Then
            assertTrue(GameStatus.IN_PROGRESS.isPlayable());

            assertFalse(GameStatus.SCORING.isPlayable());
            assertFalse(GameStatus.BLACK_WON.isPlayable());
            assertFalse(GameStatus.WHITE_WON.isPlayable());
            assertFalse(GameStatus.DRAW.isPlayable());
            assertFalse(GameStatus.RESIGNED.isPlayable());
        }
    }
}
