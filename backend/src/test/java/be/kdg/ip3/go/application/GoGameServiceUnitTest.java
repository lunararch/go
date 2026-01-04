package be.kdg.ip3.go.application;

import be.kdg.ip3.go.domain.*;
import be.kdg.ip3.go.exceptions.GameNotFoundException;
import be.kdg.ip3.go.infrastructure.cache.GameCacheService;
import be.kdg.ip3.go.messaging.GameEventPublisher;
import be.kdg.ip3.go.messaging.events.GameStartedEvent;
import be.kdg.ip3.go.messaging.events.MoveMadeEvent;
import be.kdg.ip3.go.messaging.events.PassMadeEvent;
import be.kdg.ip3.go.service.GameRegistrationService;
import be.kdg.ip3.go.shared.ProfileId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static be.kdg.ip3.go.testutil.TestDataBuilder.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("GoGameService Unit Tests")
class GoGameServiceUnitTest {

    private GoGameService goGameService;

    @Mock
    private GoGameRepository gameRepository;

    @Mock
    private GameCacheService cacheService;

    @Mock
    private GameEventPublisher eventPublisher;

    @Mock
    private GameEndService gameEndService;

    @Mock
    private GameRegistrationService registrationService;

    @Mock
    private GoAchievementService achievementService;

    @Captor
    private ArgumentCaptor<GoGame> gameCaptor;

    @Captor
    private ArgumentCaptor<GameStartedEvent> gameStartedEventCaptor;

    @Captor
    private ArgumentCaptor<MoveMadeEvent> moveMadeEventCaptor;

    @Captor
    private ArgumentCaptor<PassMadeEvent> passMadeEventCaptor;

    @BeforeEach
    void setUp() {
        lenient().when(registrationService.getPlatformGameId()).thenReturn(GameId.of("go-platform"));
        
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
        @DisplayName("should create game with correct initial state")
        void shouldCreateGameWithCorrectInitialState() {
            // Given
            GameId gameId = aGameId();
            ProfileId black = aProfileId("black");
            ProfileId white = aProfileId("white");

            // When
            GoGame game = goGameService.createGame(gameId, black, white, 9, 6.5, 30);

            // Then
            assertEquals(gameId, game.getGameId());
            assertEquals(black, game.getBlackPlayerId());
            assertEquals(white, game.getWhitePlayerId());
            assertEquals(9, game.getBoardSize());
            assertEquals(6.5, game.getKomi());
            assertEquals(GameStatus.IN_PROGRESS, game.getStatus());
            assertEquals(StoneColor.BLACK, game.getCurrentPlayer());
        }

        @Test
        @DisplayName("should save game to repository")
        void shouldSaveGameToRepository() {
            // Given
            GameId gameId = aGameId();
            ProfileId black = aProfileId("black");
            ProfileId white = aProfileId("white");

            // When
            goGameService.createGame(gameId, black, white, 9, 6.5, 30);

            // Then
            verify(gameRepository).save(gameCaptor.capture());
            assertEquals(gameId, gameCaptor.getValue().getGameId());
        }

        @Test
        @DisplayName("should cache the created game")
        void shouldCacheCreatedGame() {
            // Given
            GameId gameId = aGameId();
            ProfileId black = aProfileId("black");
            ProfileId white = aProfileId("white");

            // When
            goGameService.createGame(gameId, black, white, 9, 6.5, 30);

            // Then
            verify(cacheService).cacheGame(gameCaptor.capture());
            assertEquals(gameId, gameCaptor.getValue().getGameId());
        }

        @Test
        @DisplayName("should publish game started event")
        void shouldPublishGameStartedEvent() {
            // Given
            GameId gameId = aGameId();
            ProfileId black = aProfileId("black");
            ProfileId white = aProfileId("white");

            // When
            goGameService.createGame(gameId, black, white, 9, 6.5, 30);

            // Then
            verify(eventPublisher).publishGameStarted(gameStartedEventCaptor.capture());
            GameStartedEvent event = gameStartedEventCaptor.getValue();
            assertEquals(gameId.id(), event.getGameInstanceId());
            assertEquals(black.id(), event.getPlayer1Id());
            assertEquals(white.id(), event.getPlayer2Id());
        }
    }

    @Nested
    @DisplayName("Find By ID")
    class FindByIdTests {

        @Test
        @DisplayName("should return game from repository")
        void shouldReturnGameFromRepository() {
            // Given
            GameId gameId = aGameId();
            GoGame game = aGoGame().withGameId(gameId).build();
            when(gameRepository.findById(gameId)).thenReturn(Optional.of(game));

            // When
            GoGame result = goGameService.findById(gameId);

            // Then
            assertEquals(gameId, result.getGameId());
        }

        @Test
        @DisplayName("should throw exception when game not found")
        void shouldThrowExceptionWhenGameNotFound() {
            // Given
            GameId gameId = aGameId();
            when(gameRepository.findById(gameId)).thenReturn(Optional.empty());

            // When/Then
            assertThrows(GameNotFoundException.class, () -> goGameService.findById(gameId));
        }
    }

    @Nested
    @DisplayName("Make Move")
    class MakeMoveTests {

        @Test
        @DisplayName("should make move and update game state")
        void shouldMakeMoveAndUpdateGameState() {
            // Given
            GameId gameId = aGameId();
            GoGame game = aGoGame().withGameId(gameId).withSmallBoard().build();
            when(gameRepository.findById(gameId)).thenReturn(Optional.of(game));

            // When
            GoGame result = goGameService.makeMove(gameId, pos(4, 4));

            // Then
            assertEquals(StoneColor.BLACK, result.getBoard().getStoneAt(pos(4, 4)));
            assertEquals(StoneColor.WHITE, result.getCurrentPlayer());
        }

        @Test
        @DisplayName("should save game after move")
        void shouldSaveGameAfterMove() {
            // Given
            GameId gameId = aGameId();
            GoGame game = aGoGame().withGameId(gameId).withSmallBoard().build();
            when(gameRepository.findById(gameId)).thenReturn(Optional.of(game));

            // When
            goGameService.makeMove(gameId, pos(4, 4));

            // Then
            verify(gameRepository).save(any(GoGame.class));
        }

        @Test
        @DisplayName("should cache game after move")
        void shouldCacheGameAfterMove() {
            // Given
            GameId gameId = aGameId();
            GoGame game = aGoGame().withGameId(gameId).withSmallBoard().build();
            when(gameRepository.findById(gameId)).thenReturn(Optional.of(game));

            // When
            goGameService.makeMove(gameId, pos(4, 4));

            // Then
            verify(cacheService).cacheGame(any(GoGame.class));
        }

        @Test
        @DisplayName("should publish move made event")
        void shouldPublishMoveMadeEvent() {
            // Given
            GameId gameId = aGameId();
            GoGame game = aGoGame().withGameId(gameId).withSmallBoard().build();
            when(gameRepository.findById(gameId)).thenReturn(Optional.of(game));

            // When
            goGameService.makeMove(gameId, pos(4, 4));

            // Then
            verify(eventPublisher).publishMoveMade(moveMadeEventCaptor.capture());
            MoveMadeEvent event = moveMadeEventCaptor.getValue();
            assertEquals(gameId.id(), event.getGameId());
            assertEquals(4, event.getRow());
            assertEquals(4, event.getCol());
            assertEquals("BLACK", event.getColor());
        }

        @Test
        @DisplayName("should check achievements after move")
        void shouldCheckAchievementsAfterMove() {
            // Given
            GameId gameId = aGameId();
            GoGame game = aGoGame().withGameId(gameId).withSmallBoard().build();
            when(gameRepository.findById(gameId)).thenReturn(Optional.of(game));

            // When
            goGameService.makeMove(gameId, pos(4, 4));

            // Then
            verify(achievementService).checkAfterStonePlacement(
                    any(GoGame.class),
                    any(ProfileId.class),
                    eq(4), eq(4),
                    anyInt()
            );
        }
    }

    @Nested
    @DisplayName("Pass")
    class PassTests {

        @Test
        @DisplayName("should record pass and switch player")
        void shouldRecordPassAndSwitchPlayer() {
            // Given
            GameId gameId = aGameId();
            GoGame game = aGoGame().withGameId(gameId).build();
            when(gameRepository.findById(gameId)).thenReturn(Optional.of(game));

            // When
            GoGame result = goGameService.pass(gameId);

            // Then
            assertEquals(1, result.getConsecutivePasses());
            assertEquals(StoneColor.WHITE, result.getCurrentPlayer());
        }

        @Test
        @DisplayName("should publish pass made event")
        void shouldPublishPassMadeEvent() {
            // Given
            GameId gameId = aGameId();
            GoGame game = aGoGame().withGameId(gameId).build();
            when(gameRepository.findById(gameId)).thenReturn(Optional.of(game));

            // When
            goGameService.pass(gameId);

            // Then
            verify(eventPublisher).publishPassMade(passMadeEventCaptor.capture());
            PassMadeEvent event = passMadeEventCaptor.getValue();
            assertEquals(gameId.id(), event.getGameId());
            assertEquals(1, event.getConsecutivePasses());
        }

        @Test
        @DisplayName("should enter scoring phase after two consecutive passes")
        void shouldEnterScoringPhaseAfterTwoConsecutivePasses() {
            // Given
            GameId gameId = aGameId();
            GoGame game = aGoGame().withGameId(gameId).build();
            game.passInternal();
            when(gameRepository.findById(gameId)).thenReturn(Optional.of(game));

            // When
            GoGame result = goGameService.pass(gameId);

            // Then
            assertEquals(GameStatus.SCORING, result.getStatus());
            verify(eventPublisher).publishPassMade(passMadeEventCaptor.capture());
            assertTrue(passMadeEventCaptor.getValue().isGameEnteredScoringPhase());
        }
    }
}
