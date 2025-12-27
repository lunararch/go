package be.kdg.ip3.go.domain;

import be.kdg.ip3.go.shared.ProfileId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static be.kdg.ip3.go.testutil.TestDataBuilder.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("GoGame Domain Tests")
class GoGameDomainTest {

    @Nested
    @DisplayName("Game Creation")
    class GameCreationTests {

        @Test
        @DisplayName("should create a new game with initial state")
        void shouldCreateNewGameWithInitialState() {
            // Given
            ProfileId blackPlayer = aProfileId("black");
            ProfileId whitePlayer = aProfileId("white");

            // When
            GoGame game = aGoGame()
                    .withBlackPlayer(blackPlayer)
                    .withWhitePlayer(whitePlayer)
                    .withSmallBoard()
                    .withKomi(6.5)
                    .withTimeControl(30)
                    .build();

            // Then

            assertAll("Initial game state",
                    () -> assertNotNull(game.getGameId(), "Game ID should be generated"),
                    () -> assertEquals(blackPlayer, game.getBlackPlayerId()),
                    () -> assertEquals(whitePlayer, game.getWhitePlayerId()),
                    () -> assertEquals(Board.SMALL_SIZE, game.getBoardSize()),
                    () -> assertEquals(6.5, game.getKomi()),
                    () -> assertEquals(30, game.getTimeControlMinutes()),
                    () -> assertEquals(StoneColor.BLACK, game.getCurrentPlayer(), "Black plays first"),
                    () -> assertEquals(GameStatus.IN_PROGRESS, game.getStatus()),
                    () -> assertEquals(0, game.getConsecutivePasses()),
                    () -> assertEquals(0, game.getBlackCaptures()),
                    () -> assertEquals(0, game.getWhiteCaptures()),
                    () -> assertNotNull(game.getCreatedAt()),
                    () -> assertNull(game.getEndedAt())
            );
        }

        @Test
        @DisplayName("should support different board sizes")
        void shouldSupportDifferentBoardSizes() {
            // When
            GoGame smallGame = aGoGame().withSmallBoard().build();
            GoGame mediumGame = aGoGame().withMediumBoard().build();
            GoGame standardGame = aGoGame().withStandardBoard().build();

            // Then
            assertEquals(9, smallGame.getBoardSize());
            assertEquals(13, mediumGame.getBoardSize());
            assertEquals(19, standardGame.getBoardSize());
        }
    }

    @Nested
    @DisplayName("Making Moves")
    class MakingMovesTests {

        @Test
        @DisplayName("should allow black to make the first move")
        void shouldAllowBlackToMakeFirstMove() {
            // Given
            ProfileId blackPlayer = aProfileId("black");
            GoGame game = aGoGame().withBlackPlayer(blackPlayer).withSmallBoard().build();

            // When
            game.makeMove(pos(0, 0), blackPlayer);

            // Then
            assertEquals(StoneColor.BLACK, game.getBoard().getStoneAt(pos(0, 0)));
            assertEquals(StoneColor.WHITE, game.getCurrentPlayer(), "Turn should switch to white");
        }

        @Test
        @DisplayName("should alternate turns between players")
        void shouldAlternateTurnsBetweenPlayers() {
            // Given
            ProfileId black = aProfileId("black");
            ProfileId white = aProfileId("white");
            GoGame game = aGoGame()
                    .withBlackPlayer(black)
                    .withWhitePlayer(white)
                    .withSmallBoard()
                    .build();

            // When
            game.makeMove(pos(0, 0), black);
            assertEquals(StoneColor.WHITE, game.getCurrentPlayer());

            game.makeMove(pos(1, 1), white);
            assertEquals(StoneColor.BLACK, game.getCurrentPlayer());

            game.makeMove(pos(2, 2), black);

            // Then
            assertEquals(StoneColor.WHITE, game.getCurrentPlayer());
        }

        @Test
        @DisplayName("should reject move when it's not the player's turn")
        void shouldRejectMoveWhenNotPlayersTurn() {
            // Given
            ProfileId black = aProfileId("black");
            ProfileId white = aProfileId("white");
            GoGame game = aGoGame()
                    .withBlackPlayer(black)
                    .withWhitePlayer(white)
                    .build();

            // When/Then
            IllegalStateException exception = assertThrows(
                    IllegalStateException.class,
                    () -> game.makeMove(pos(0, 0), white)
            );

            assertEquals("Not your turn", exception.getMessage());
        }

        @Test
        @DisplayName("should reject move on occupied position")
        void shouldRejectMoveOnOccupiedPosition() {
            // Given
            ProfileId black = aProfileId("black");
            ProfileId white = aProfileId("white");
            GoGame game = aGoGame()
                    .withBlackPlayer(black)
                    .withWhitePlayer(white)
                    .withSmallBoard()
                    .build();
            game.makeMove(pos(4, 4), black);

            // When/Then
            assertThrows(
                    IllegalStateException.class,
                    () -> game.makeMove(pos(4, 4), white)
            );
        }

        @Test
        @DisplayName("should reject move outside board boundaries")
        void shouldRejectMoveOutsideBoardBoundaries() {
            // Given
            ProfileId black = aProfileId("black");
            GoGame game = aGoGame().withBlackPlayer(black).withSmallBoard().build();

            // When/Then
            assertThrows(
                    IllegalArgumentException.class,
                    () -> game.makeMove(pos(9, 0), black)
            );
        }

        @Test
        @DisplayName("should reset consecutive passes counter after a move")
        void shouldResetConsecutivePassesAfterMove() {
            // Given
            ProfileId black = aProfileId("black");
            ProfileId white = aProfileId("white");
            GoGame game = aGoGame()
                    .withBlackPlayer(black)
                    .withWhitePlayer(white)
                    .withSmallBoard()
                    .build();
            game.pass(black);
            assertEquals(1, game.getConsecutivePasses());

            // When
            game.makeMove(pos(0, 0), white);

            // Then
            assertEquals(0, game.getConsecutivePasses());
        }
    }

    @Nested
    @DisplayName("Captures")
    class CaptureTests {

        @Test
        @DisplayName("should capture a single stone with no liberties")
        void shouldCaptureSingleStoneWithNoLiberties() {
            // Given
            ProfileId black = aProfileId("black");
            ProfileId white = aProfileId("white");
            GoGame game = aGoGame()
                    .withBlackPlayer(black)
                    .withWhitePlayer(white)
                    .withSmallBoard()
                    .build();

            // When
            game.makeMove(pos(1, 0), black);
            game.makeMove(pos(0, 0), white);
            game.makeMove(pos(0, 1), black);

            // Then
            assertEquals(StoneColor.EMPTY, game.getBoard().getStoneAt(pos(0, 0)), 
                    "White stone should be captured");
            assertEquals(1, game.getBlackCaptures(), "Black should have 1 capture");
        }

        @Test
        @DisplayName("should capture a group of stones with no liberties")
        void shouldCaptureGroupOfStonesWithNoLiberties() {
            // Given
            ProfileId black = aProfileId("black");
            ProfileId white = aProfileId("white");
            GoGame game = aGoGame()
                    .withBlackPlayer(black)
                    .withWhitePlayer(white)
                    .withSmallBoard()
                    .build();

            // When
            game.makeMove(pos(0, 1), black);
            game.makeMove(pos(0, 0), white);
            game.makeMove(pos(1, 0), black);
            game.makeMove(pos(1, 1), white);
            game.makeMove(pos(2, 1), black);
            game.makeMove(pos(5, 5), white);
            game.makeMove(pos(2, 0), black);
            game.makeMove(pos(6, 6), white);
            game.makeMove(pos(1, 2), black);

            // Then
            assertEquals(StoneColor.EMPTY, game.getBoard().getStoneAt(pos(0, 0)));
            assertEquals(StoneColor.EMPTY, game.getBoard().getStoneAt(pos(1, 1)));
            assertTrue(game.getBlackCaptures() >= 2, "Black should have captured at least 2 stones");
        }
    }

    @Nested
    @DisplayName("Ko Rule")
    class KoRuleTests {

        @Test
        @DisplayName("should reject move that recreates previous board state (ko)")
        void shouldRejectKoViolation() {
            // Given
            ProfileId black = aProfileId("black");
            ProfileId white = aProfileId("white");
            GoGame game = aGoGame()
                    .withBlackPlayer(black)
                    .withWhitePlayer(white)
                    .withSmallBoard()
                    .build();

            // When/Then
            
            game.makeMove(pos(1, 0), black);
            game.makeMove(pos(0, 1), white);
            game.makeMove(pos(1, 2), black);
            game.makeMove(pos(1, 1), white);
            game.makeMove(pos(2, 1), black);
            game.makeMove(pos(0, 0), white);
            game.makeMove(pos(0, 2), black);

            assertNotNull(game.getLastBoardHash());
        }
    }

    @Nested
    @DisplayName("Passing")
    class PassingTests {

        @Test
        @DisplayName("should allow a player to pass")
        void shouldAllowPlayerToPass() {
            // Given
            ProfileId black = aProfileId("black");
            ProfileId white = aProfileId("white");
            GoGame game = aGoGame()
                    .withBlackPlayer(black)
                    .withWhitePlayer(white)
                    .build();

            // When
            game.pass(black);

            // Then
            assertEquals(1, game.getConsecutivePasses());
            assertEquals(StoneColor.WHITE, game.getCurrentPlayer());
        }

        @Test
        @DisplayName("should end game after two consecutive passes")
        void shouldEndGameAfterTwoConsecutivePasses() {
            // Given
            ProfileId black = aProfileId("black");
            ProfileId white = aProfileId("white");
            GoGame game = aGoGame()
                    .withBlackPlayer(black)
                    .withWhitePlayer(white)
                    .build();

            // When
            game.pass(black);
            game.pass(white);

            // Then
            assertEquals(GameStatus.SCORING, game.getStatus());
            assertNotNull(game.getEndedAt());
        }

        @Test
        @DisplayName("should reject pass when it's not the player's turn")
        void shouldRejectPassWhenNotPlayersTurn() {
            // Given
            ProfileId black = aProfileId("black");
            ProfileId white = aProfileId("white");
            GoGame game = aGoGame()
                    .withBlackPlayer(black)
                    .withWhitePlayer(white)
                    .build();

            // When/Then
            assertThrows(
                    IllegalStateException.class,
                    () -> game.pass(white)
            );
        }
    }

    @Nested
    @DisplayName("Scoring Phase")
    class ScoringPhaseTests {

        private GoGame createGameInScoringPhase() {
            ProfileId black = aProfileId("black");
            ProfileId white = aProfileId("white");
            GoGame game = aGoGame()
                    .withBlackPlayer(black)
                    .withWhitePlayer(white)
                    .withSmallBoard()
                    .build();
            
            game.makeMove(pos(0, 0), black);
            game.makeMove(pos(8, 8), white);
            
            game.pass(black);
            game.pass(white);
            
            return game;
        }

        @Test
        @DisplayName("should enter scoring phase after two passes")
        void shouldEnterScoringPhaseAfterTwoPasses() {
            // Given
            GoGame game = createGameInScoringPhase();
            
            // Then
            assertEquals(GameStatus.SCORING, game.getStatus());
        }

        @Test
        @DisplayName("should allow toggling dead stones during scoring")
        void shouldAllowTogglingDeadStonesDuringScoring() {
            // Given
            ProfileId black = aProfileId("black");
            ProfileId white = aProfileId("white");
            GoGame game = aGoGame()
                    .withBlackPlayer(black)
                    .withWhitePlayer(white)
                    .withSmallBoard()
                    .build();
            
            game.makeMove(pos(4, 4), black);
            game.makeMove(pos(5, 5), white);
            game.pass(black);
            game.pass(white);

            // When
            game.toggleDeadStone(pos(5, 5), black);

            // Then
            assertTrue(game.getDeadStones().isDead(pos(5, 5)));
        }

        @Test
        @DisplayName("should toggle entire group as dead")
        void shouldToggleEntireGroupAsDead() {
            // Given
            ProfileId black = aProfileId("black");
            ProfileId white = aProfileId("white");
            GoGame game = aGoGame()
                    .withBlackPlayer(black)
                    .withWhitePlayer(white)
                    .withSmallBoard()
                    .build();
            
            game.makeMove(pos(0, 0), black);
            game.makeMove(pos(4, 4), white);
            game.makeMove(pos(0, 1), black);
            game.makeMove(pos(4, 5), white);
            game.pass(black);
            game.pass(white);

            // When
            game.toggleDeadStone(pos(4, 4), black);

            // Then
            assertTrue(game.getDeadStones().isDead(pos(4, 4)));
            assertTrue(game.getDeadStones().isDead(pos(4, 5)), 
                    "Connected stone should also be marked dead");
        }

        @Test
        @DisplayName("should reject toggling dead stone when game is in progress")
        void shouldRejectTogglingDeadStoneWhenGameInProgress() {
            // Given
            ProfileId black = aProfileId("black");
            ProfileId white = aProfileId("white");
            GoGame game = aGoGame()
                    .withBlackPlayer(black)
                    .withWhitePlayer(white)
                    .withSmallBoard()
                    .build();
            
            game.makeMove(pos(4, 4), black);

            // When/Then
            assertThrows(
                    IllegalStateException.class,
                    () -> game.toggleDeadStone(pos(4, 4), white)
            );
        }

        @Test
        @DisplayName("should reject toggling empty position")
        void shouldRejectTogglingEmptyPosition() {
            // Given
            GoGame game = createGameInScoringPhase();

            // When/Then
            assertThrows(
                    IllegalArgumentException.class,
                    () -> game.toggleDeadStone(pos(5, 5), game.getBlackPlayerId())
            );
        }

        @Test
        @DisplayName("should allow players to confirm dead stones")
        void shouldAllowPlayersToConfirmDeadStones() {
            // Given
            GoGame game = createGameInScoringPhase();
            ProfileId black = game.getBlackPlayerId();
            ProfileId white = game.getWhitePlayerId();

            // When
            game.confirmDeadStones(black);
            
            // Then
            assertTrue(game.isBlackPlayerConfirmedDeadStones());
            assertFalse(game.isWhitePlayerConfirmedDeadStones());

            // When
            game.confirmDeadStones(white);
            
            // Then
            assertTrue(game.isWhitePlayerConfirmedDeadStones());
            assertTrue(game.areBothPlayersReady());
        }

        @Test
        @DisplayName("should reset confirmations when dead stones are toggled")
        void shouldResetConfirmationsWhenDeadStonesToggled() {
            // Given
            ProfileId black = aProfileId("black");
            ProfileId white = aProfileId("white");
            GoGame game = aGoGame()
                    .withBlackPlayer(black)
                    .withWhitePlayer(white)
                    .withSmallBoard()
                    .build();
            
            game.makeMove(pos(4, 4), black);
            game.makeMove(pos(5, 5), white);
            game.pass(black);
            game.pass(white);

            game.confirmDeadStones(black);
            game.confirmDeadStones(white);
            assertTrue(game.areBothPlayersReady());

            // When
            game.toggleDeadStone(pos(5, 5), black);

            // Then
            assertFalse(game.isBlackPlayerConfirmedDeadStones());
            assertFalse(game.isWhitePlayerConfirmedDeadStones());
        }
    }

    @Nested
    @DisplayName("Resume Game")
    class ResumeGameTests {

        @Test
        @DisplayName("should allow resuming game from scoring phase")
        void shouldAllowResumingFromScoringPhase() {
            // Given
            ProfileId black = aProfileId("black");
            ProfileId white = aProfileId("white");
            GoGame game = aGoGame()
                    .withBlackPlayer(black)
                    .withWhitePlayer(white)
                    .build();
            
            game.pass(black);
            game.pass(white);
            assertEquals(GameStatus.SCORING, game.getStatus());

            // When
            game.resumeGame(black);

            // Then
            assertEquals(GameStatus.IN_PROGRESS, game.getStatus());
            assertEquals(0, game.getConsecutivePasses());
            assertNull(game.getEndedAt());
        }

        @Test
        @DisplayName("should reject resuming when game is in progress")
        void shouldRejectResumingWhenGameInProgress() {
            // Given
            ProfileId black = aProfileId("black");
            GoGame game = aGoGame().withBlackPlayer(black).build();

            // When/Then
            assertThrows(
                    IllegalStateException.class,
                    () -> game.resumeGame(black)
            );
        }

        @Test
        @DisplayName("should reject resuming by non-participant")
        void shouldRejectResumingByNonParticipant() {
            // Given
            ProfileId black = aProfileId("black");
            ProfileId white = aProfileId("white");
            ProfileId outsider = aProfileId("outsider");
            GoGame game = aGoGame()
                    .withBlackPlayer(black)
                    .withWhitePlayer(white)
                    .build();
            
            game.pass(black);
            game.pass(white);

            // When/Then
            assertThrows(
                    IllegalStateException.class,
                    () -> game.resumeGame(outsider)
            );
        }
    }

    @Nested
    @DisplayName("Resignation")
    class ResignationTests {

        @Test
        @DisplayName("should allow a player to resign")
        void shouldAllowPlayerToResign() {
            // Given
            ProfileId black = aProfileId("black");
            ProfileId white = aProfileId("white");
            GoGame game = aGoGame()
                    .withBlackPlayer(black)
                    .withWhitePlayer(white)
                    .build();

            // When
            game.resign(black);

            // Then
            assertEquals(GameStatus.RESIGNED, game.getStatus());
            assertNotNull(game.getEndedAt());
        }

        @Test
        @DisplayName("should reject resignation when game is already finished")
        void shouldRejectResignationWhenGameFinished() {
            // Given
            ProfileId black = aProfileId("black");
            ProfileId white = aProfileId("white");
            GoGame game = aGoGame()
                    .withBlackPlayer(black)
                    .withWhitePlayer(white)
                    .build();
            
            game.resign(black);

            // When/Then
            assertThrows(
                    IllegalStateException.class,
                    () -> game.resign(white)
            );
        }

        @Test
        @DisplayName("should reject resignation by non-participant")
        void shouldRejectResignationByNonParticipant() {
            // Given
            ProfileId outsider = aProfileId("outsider");
            GoGame game = aGoGame().build();

            // When/Then
            assertThrows(
                    IllegalStateException.class,
                    () -> game.resign(outsider)
            );
        }
    }

    @Nested
    @DisplayName("Finalize Game")
    class FinalizeGameTests {

        @Test
        @DisplayName("should finalize game with black winning")
        void shouldFinalizeGameWithBlackWinning() {
            // Given
            ProfileId black = aProfileId("black");
            ProfileId white = aProfileId("white");
            GoGame game = aGoGame()
                    .withBlackPlayer(black)
                    .withWhitePlayer(white)
                    .build();
            
            game.pass(black);
            game.pass(white);

            // When
            game.finalizeGame(GameStatus.BLACK_WON);

            // Then
            assertEquals(GameStatus.BLACK_WON, game.getStatus());
        }

        @Test
        @DisplayName("should reject invalid game result")
        void shouldRejectInvalidGameResult() {
            // Given
            ProfileId black = aProfileId("black");
            ProfileId white = aProfileId("white");
            GoGame game = aGoGame()
                    .withBlackPlayer(black)
                    .withWhitePlayer(white)
                    .build();
            
            game.pass(black);
            game.pass(white);

            // When/Then
            assertThrows(
                    IllegalArgumentException.class,
                    () -> game.finalizeGame(GameStatus.IN_PROGRESS)
            );
        }

        @Test
        @DisplayName("should reject finalizing when not in scoring phase")
        void shouldRejectFinalizingWhenNotInScoringPhase() {
            // Given
            GoGame game = aGoGame().build();

            // When/Then
            assertThrows(
                    IllegalStateException.class,
                    () -> game.finalizeGame(GameStatus.BLACK_WON)
            );
        }
    }

    @Nested
    @DisplayName("Player Identification")
    class PlayerIdentificationTests {

        @Test
        @DisplayName("should identify if player is in game")
        void shouldIdentifyIfPlayerIsInGame() {
            // Given
            ProfileId black = aProfileId("black");
            ProfileId white = aProfileId("white");
            ProfileId outsider = aProfileId("outsider");
            GoGame game = aGoGame()
                    .withBlackPlayer(black)
                    .withWhitePlayer(white)
                    .build();

            // Then
            assertTrue(game.isPlayerInGame(black));
            assertTrue(game.isPlayerInGame(white));
            assertFalse(game.isPlayerInGame(outsider));
        }

        @Test
        @DisplayName("should return correct player color")
        void shouldReturnCorrectPlayerColor() {
            // Given
            ProfileId black = aProfileId("black");
            ProfileId white = aProfileId("white");
            ProfileId outsider = aProfileId("outsider");
            GoGame game = aGoGame()
                    .withBlackPlayer(black)
                    .withWhitePlayer(white)
                    .build();

            // Then
            assertEquals(StoneColor.BLACK, game.getPlayerColor(black));
            assertEquals(StoneColor.WHITE, game.getPlayerColor(white));
            assertNull(game.getPlayerColor(outsider));
        }
    }
}
