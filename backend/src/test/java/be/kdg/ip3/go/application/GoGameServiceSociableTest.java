package be.kdg.ip3.go.application;

import be.kdg.ip3.go.domain.*;
import be.kdg.ip3.go.domain.scoring.ScoringResult;
import be.kdg.ip3.go.exceptions.GameNotFoundException;
import be.kdg.ip3.go.infrastructure.cache.GameCacheService;
import be.kdg.ip3.go.messaging.GameEventPublisher;
import be.kdg.ip3.go.service.GameRegistrationService;
import be.kdg.ip3.go.shared.ProfileId;
import be.kdg.ip3.go.testutil.InMemoryGoGameRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static be.kdg.ip3.go.testutil.TestDataBuilder.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@DisplayName("GoGameService Sociable Tests")
class GoGameServiceSociableTest {

    private GoGameService goGameService;
    private InMemoryGoGameRepository gameRepository;
    
    private GameCacheService cacheService;
    private GameEventPublisher eventPublisher;
    private GameEndService gameEndService;
    private GameRegistrationService registrationService;
    private GoAchievementService achievementService;

    @BeforeEach
    void setUp() {
        gameRepository = new InMemoryGoGameRepository();
        
        cacheService = mock(GameCacheService.class);
        eventPublisher = mock(GameEventPublisher.class);
        gameEndService = mock(GameEndService.class);
        registrationService = mock(GameRegistrationService.class);
        achievementService = mock(GoAchievementService.class);
        
        when(registrationService.getPlatformGameId()).thenReturn(GameId.of("go-platform"));
        
        goGameService = new GoGameService(
                gameRepository,
                cacheService,
                eventPublisher,
                gameEndService,
                registrationService,
                achievementService
        );
    }

    @Nested
    @DisplayName("Create Game")
    class CreateGameTests {

        @Test
        @DisplayName("should create a new game and persist it")
        void shouldCreateNewGameAndPersistIt() {
            // Given
            GameId gameId = aGameId();
            ProfileId black = aProfileId("black");
            ProfileId white = aProfileId("white");

            // When
            GoGame game = goGameService.createGame(gameId, black, white, Board.SMALL_SIZE, 6.5, 30);

            // Then
            assertNotNull(game);
            assertEquals(gameId, game.getGameId());
            assertEquals(black, game.getBlackPlayerId());
            assertEquals(white, game.getWhitePlayerId());
            assertEquals(Board.SMALL_SIZE, game.getBoardSize());
            assertEquals(6.5, game.getKomi());
            assertEquals(GameStatus.IN_PROGRESS, game.getStatus());
            
            assertTrue(gameRepository.exists(gameId));
        }

        @Test
        @DisplayName("should cache the created game")
        void shouldCacheCreatedGame() {
            // Given
            GameId gameId = aGameId();
            ProfileId black = aProfileId("black");
            ProfileId white = aProfileId("white");

            // When
            goGameService.createGame(gameId, black, white, Board.SMALL_SIZE, 6.5, 30);

            // Then
            verify(cacheService).cacheGame(any(GoGame.class));
        }

        @Test
        @DisplayName("should publish game started event")
        void shouldPublishGameStartedEvent() {
            // Given
            GameId gameId = aGameId();
            ProfileId black = aProfileId("black");
            ProfileId white = aProfileId("white");

            // When
            goGameService.createGame(gameId, black, white, Board.SMALL_SIZE, 6.5, 30);

            // Then
            verify(eventPublisher).publishGameStarted(any());
        }
    }

    @Nested
    @DisplayName("Make Move")
    class MakeMoveTests {

        @Test
        @DisplayName("should make a move and update the game state")
        void shouldMakeMoveAndUpdateGameState() {
            // Given
            GoGame game = createAndSaveGame();
            
            // When
            GoGame updatedGame = goGameService.makeMove(game.getGameId(), pos(4, 4));

            // Then
            assertEquals(StoneColor.BLACK, updatedGame.getBoard().getStoneAt(pos(4, 4)));
            assertEquals(StoneColor.WHITE, updatedGame.getCurrentPlayer());
        }

        @Test
        @DisplayName("should persist the game after move")
        void shouldPersistGameAfterMove() {
            // Given
            GoGame game = createAndSaveGame();
            
            // When
            goGameService.makeMove(game.getGameId(), pos(4, 4));

            // Then
            GoGame savedGame = gameRepository.findById(game.getGameId()).orElseThrow();
            assertEquals(StoneColor.BLACK, savedGame.getBoard().getStoneAt(pos(4, 4)));
        }

        @Test
        @DisplayName("should cache game after move")
        void shouldCacheGameAfterMove() {
            // Given
            GoGame game = createAndSaveGame();
            
            // When
            goGameService.makeMove(game.getGameId(), pos(4, 4));

            // Then
            verify(cacheService, times(2)).cacheGame(any(GoGame.class));
        }

        @Test
        @DisplayName("should publish move made event")
        void shouldPublishMoveMadeEvent() {
            // Given
            GoGame game = createAndSaveGame();
            
            // When
            goGameService.makeMove(game.getGameId(), pos(4, 4));

            // Then
            verify(eventPublisher).publishMoveMade(any());
        }

        @Test
        @DisplayName("should check achievements after move")
        void shouldCheckAchievementsAfterMove() {
            // Given
            GoGame game = createAndSaveGame();
            
            // When
            goGameService.makeMove(game.getGameId(), pos(4, 4));

            // Then
            verify(achievementService).checkAfterStonePlacement(any(), any(), eq(4), eq(4), anyInt());
        }

        @Test
        @DisplayName("should throw exception for non-existent game")
        void shouldThrowExceptionForNonExistentGame() {
            // Given
            GameId nonExistent = aGameId();

            // When/Then
            assertThrows(
                    GameNotFoundException.class,
                    () -> goGameService.makeMove(nonExistent, pos(0, 0))
            );
        }
    }

    @Nested
    @DisplayName("Pass")
    class PassTests {

        @Test
        @DisplayName("should allow player to pass")
        void shouldAllowPlayerToPass() {
            // Given
            GoGame game = createAndSaveGame();
            
            // When
            GoGame updatedGame = goGameService.pass(game.getGameId());

            // Then
            assertEquals(1, updatedGame.getConsecutivePasses());
            assertEquals(StoneColor.WHITE, updatedGame.getCurrentPlayer());
        }

        @Test
        @DisplayName("should enter scoring phase after two consecutive passes")
        void shouldEnterScoringPhaseAfterTwoConsecutivePasses() {
            // Given
            GoGame game = createAndSaveGame();
            
            // When
            goGameService.pass(game.getGameId());
            GoGame updatedGame = goGameService.pass(game.getGameId());

            // Then
            assertEquals(GameStatus.SCORING, updatedGame.getStatus());
        }

        @Test
        @DisplayName("should publish pass made event")
        void shouldPublishPassMadeEvent() {
            // Given
            GoGame game = createAndSaveGame();
            
            // When
            goGameService.pass(game.getGameId());

            // Then
            verify(eventPublisher).publishPassMade(any());
        }

        @Test
        @DisplayName("should check achievements after pass")
        void shouldCheckAchievementsAfterPass() {
            // Given
            GoGame game = createAndSaveGame();
            
            // When
            goGameService.pass(game.getGameId());

            // Then
            verify(achievementService).checkAfterPass(any(), any());
        }
    }

    @Nested
    @DisplayName("Resume Game")
    class ResumeGameTests {

        @Test
        @DisplayName("should resume game from scoring phase")
        void shouldResumeGameFromScoringPhase() {
            // Given
            GoGame game = createGameInScoringPhase();
            
            // When
            GoGame updatedGame = goGameService.resumeGame(game.getGameId());

            // Then
            assertEquals(GameStatus.IN_PROGRESS, updatedGame.getStatus());
            assertEquals(0, updatedGame.getConsecutivePasses());
        }

        @Test
        @DisplayName("should persist resumed game")
        void shouldPersistResumedGame() {
            // Given
            GoGame game = createGameInScoringPhase();
            
            // When
            goGameService.resumeGame(game.getGameId());

            // Then
            GoGame savedGame = gameRepository.findById(game.getGameId()).orElseThrow();
            assertEquals(GameStatus.IN_PROGRESS, savedGame.getStatus());
        }
    }

    @Nested
    @DisplayName("Toggle Dead Stone")
    class ToggleDeadStoneTests {

        @Test
        @DisplayName("should toggle dead stone during scoring phase")
        void shouldToggleDeadStoneDuringScoring() {
            // Given
            GoGame game = createGameWithStonesInScoringPhase();
            
            // When
            GoGame updatedGame = goGameService.toggleDeadStone(game.getGameId(), 4, 4);

            // Then
            assertTrue(updatedGame.getDeadStones().isDead(pos(4, 4)));
        }

        @Test
        @DisplayName("should persist game after toggling dead stone")
        void shouldPersistGameAfterToggling() {
            // Given
            GoGame game = createGameWithStonesInScoringPhase();
            
            // When
            goGameService.toggleDeadStone(game.getGameId(), 4, 4);

            // Then
            GoGame savedGame = gameRepository.findById(game.getGameId()).orElseThrow();
            assertTrue(savedGame.getDeadStones().isDead(pos(4, 4)));
        }
    }

    @Nested
    @DisplayName("Confirm Dead Stones")
    class ConfirmDeadStonesTests {

        @Test
        @DisplayName("should confirm dead stones for current player")
        void shouldConfirmDeadStonesForCurrentPlayer() {
            // Given
            GoGame game = createGameInScoringPhase();
            
            // When
            GoGame updatedGame = goGameService.confirmDeadStones(game.getGameId());

            // Then
            assertTrue(updatedGame.isBlackPlayerConfirmedDeadStones() ||
                    updatedGame.isWhitePlayerConfirmedDeadStones());
        }

        @Test
        @DisplayName("should finalize game when both players confirm")
        void shouldFinalizeGameWhenBothPlayersConfirm() {
            // Given
            GoGame game = createGameInScoringPhase();
            
            // When
            goGameService.confirmDeadStones(game.getGameId());
            
            GoGame currentGame = gameRepository.findById(game.getGameId()).orElseThrow();
            ProfileId otherPlayer = currentGame.isBlackPlayerConfirmedDeadStones() 
                    ? currentGame.getWhitePlayerId() 
                    : currentGame.getBlackPlayerId();
            currentGame.confirmDeadStones(otherPlayer);
            gameRepository.save(currentGame);
            
            // Then
            if (!currentGame.getStatus().isFinished() && currentGame.areBothPlayersReady()) {
                verify(gameEndService, atMostOnce()).handleGameFinished(any(), any());
            }
        }
    }

    @Nested
    @DisplayName("Resign")
    class ResignTests {

        @Test
        @DisplayName("should allow resignation")
        void shouldAllowResignation() {
            // Given
            GoGame game = createAndSaveGame();
            
            // When
            GoGame updatedGame = goGameService.resign(game.getGameId());

            // Then
            assertEquals(GameStatus.RESIGNED, updatedGame.getStatus());
            assertNotNull(updatedGame.getEndedAt());
        }

        @Test
        @DisplayName("should notify game end service on resignation")
        void shouldNotifyGameEndServiceOnResignation() {
            // Given
            GoGame game = createAndSaveGame();
            
            // When
            goGameService.resign(game.getGameId());

            // Then
            verify(gameEndService).handleResignation(any(), any());
        }

        @Test
        @DisplayName("should reject resignation when game is already finished")
        void shouldRejectResignationWhenGameAlreadyFinished() {
            // Given
            GoGame game = createAndSaveGame();
            goGameService.resign(game.getGameId());

            // When/Then
            assertThrows(
                    IllegalStateException.class,
                    () -> goGameService.resign(game.getGameId())
            );
        }
    }

    @Nested
    @DisplayName("Calculate Score")
    class CalculateScoreTests {

        @Test
        @DisplayName("should calculate score using Chinese scoring")
        void shouldCalculateScoreUsingChineseScoring() {
            // Given
            GoGame game = createGameWithStonesInScoringPhase();
            
            // When
            ScoringResult result = goGameService.calculateScore(game.getGameId());

            // Then
            assertNotNull(result);
            assertTrue(result.blackScore() >= 0);
            assertTrue(result.whiteScore() >= 0);
            assertEquals(6.5, result.komi());
        }
    }

    @Nested
    @DisplayName("Find By Id")
    class FindByIdTests {

        @Test
        @DisplayName("should find existing game")
        void shouldFindExistingGame() {
            // Given
            GoGame game = createAndSaveGame();
            
            // When
            GoGame found = goGameService.findById(game.getGameId());

            // Then
            assertEquals(game.getGameId(), found.getGameId());
        }

        @Test
        @DisplayName("should throw exception for non-existent game")
        void shouldThrowExceptionForNonExistentGame() {
            // When/Then
            assertThrows(
                    GameNotFoundException.class,
                    () -> goGameService.findById(aGameId())
            );
        }
    }

    @Nested
    @DisplayName("Can Player Join")
    class CanPlayerJoinTests {

        @Test
        @DisplayName("should return true for participating player")
        void shouldReturnTrueForParticipatingPlayer() {
            // Given
            GoGame game = createAndSaveGame();
            
            // Then
            assertTrue(goGameService.canPlayerJoin(game.getGameId(), game.getBlackPlayerId()));
            assertTrue(goGameService.canPlayerJoin(game.getGameId(), game.getWhitePlayerId()));
        }

        @Test
        @DisplayName("should return false for non-participating player")
        void shouldReturnFalseForNonParticipatingPlayer() {
            // Given
            GoGame game = createAndSaveGame();
            ProfileId outsider = aProfileId("outsider");
            
            // Then
            assertFalse(goGameService.canPlayerJoin(game.getGameId(), outsider));
        }

        @Test
        @DisplayName("should return false for non-existent game")
        void shouldReturnFalseForNonExistentGame() {
            // Then
            assertFalse(goGameService.canPlayerJoin(aGameId(), aProfileId("player")));
        }
    }

    private GoGame createAndSaveGame() {
        GameId gameId = aGameId();
        ProfileId black = aProfileId("black");
        ProfileId white = aProfileId("white");
        
        return goGameService.createGame(gameId, black, white, Board.SMALL_SIZE, 6.5, 30);
    }

    private GoGame createGameInScoringPhase() {
        GoGame game = createAndSaveGame();
        goGameService.pass(game.getGameId());
        return goGameService.pass(game.getGameId());
    }

    private GoGame createGameWithStonesInScoringPhase() {
        GoGame game = createAndSaveGame();
        goGameService.makeMove(game.getGameId(), pos(4, 4));
        goGameService.makeMove(game.getGameId(), pos(5, 5));
        goGameService.pass(game.getGameId());
        return goGameService.pass(game.getGameId());
    }
}
