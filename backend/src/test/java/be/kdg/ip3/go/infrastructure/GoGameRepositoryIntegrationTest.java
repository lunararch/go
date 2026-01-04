package be.kdg.ip3.go.infrastructure;

import be.kdg.ip3.go.config.TestSecurityConfig;
import be.kdg.ip3.go.domain.*;
import be.kdg.ip3.go.shared.ProfileId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.util.Optional;
import java.util.UUID;

import static be.kdg.ip3.go.testutil.TestDataBuilder.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Testcontainers
@ActiveProfiles("test")
@Import(TestSecurityConfig.class)
@DisplayName("GoGame Repository Integration Tests")
class GoGameRepositoryIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(DockerImageName.parse("postgres:16-alpine"))
            .withDatabaseName("go_game_test")
            .withUsername("test")
            .withPassword("test");

    @Container
    static RabbitMQContainer rabbitmq = new RabbitMQContainer(DockerImageName.parse("rabbitmq:3.13-alpine"));

    @Container
    static GenericContainer<?> redis = new GenericContainer<>(DockerImageName.parse("redis:7-alpine"))
            .withExposedPorts(6379);

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.rabbitmq.host", rabbitmq::getHost);
        registry.add("spring.rabbitmq.port", rabbitmq::getAmqpPort);
        registry.add("spring.rabbitmq.username", () -> "guest");
        registry.add("spring.rabbitmq.password", () -> "guest");
        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port", () -> redis.getMappedPort(6379));
        registry.add("game.registration.enabled", () -> "false");
    }

    @Autowired
    private GoGameRepository gameRepository;

    @Nested
    @DisplayName("Save")
    class SaveTests {

        @Test
        @DisplayName("should save new game")
        void shouldSaveNewGame() {
            // Given
            GameId gameId = GameId.of("save-test-" + UUID.randomUUID());
            GoGame game = aGoGame()
                    .withGameId(gameId)
                    .withSmallBoard()
                    .build();

            // When
            gameRepository.save(game);

            // Then
            Optional<GoGame> found = gameRepository.findById(gameId);
            assertTrue(found.isPresent());
            assertEquals(gameId, found.get().getGameId());
        }

        @Test
        @DisplayName("should save game with moves")
        void shouldSaveGameWithMoves() {
            // Given
            GameId gameId = GameId.of("moves-test-" + UUID.randomUUID());
            ProfileId blackPlayer = aProfileId("black");
            GoGame game = aGoGame()
                    .withGameId(gameId)
                    .withBlackPlayer(blackPlayer)
                    .withSmallBoard()
                    .build();

            game.makeMove(pos(4, 4), blackPlayer);

            // When
            gameRepository.save(game);

            // Then
            Optional<GoGame> found = gameRepository.findById(gameId);
            assertTrue(found.isPresent());
            assertEquals(StoneColor.BLACK, found.get().getBoard().getStoneAt(pos(4, 4)));
        }

        @Test
        @DisplayName("should update existing game")
        void shouldUpdateExistingGame() {
            // Given
            GameId gameId = GameId.of("update-test-" + UUID.randomUUID());
            ProfileId blackPlayer = aProfileId("black");
            GoGame game = aGoGame()
                    .withGameId(gameId)
                    .withBlackPlayer(blackPlayer)
                    .withSmallBoard()
                    .build();
            
            gameRepository.save(game);

            // When
            Optional<GoGame> savedGame = gameRepository.findById(gameId);
            GoGame gameToUpdate = savedGame.get();
            gameToUpdate.makeMove(pos(0, 0), blackPlayer);
            gameRepository.save(gameToUpdate);

            // Then
            Optional<GoGame> updated = gameRepository.findById(gameId);
            assertTrue(updated.isPresent());
            assertEquals(StoneColor.BLACK, updated.get().getBoard().getStoneAt(pos(0, 0)));
        }
    }

    @Nested
    @DisplayName("Find By ID")
    class FindByIdTests {

        @Test
        @DisplayName("should find game by ID")
        void shouldFindGameById() {
            // Given
            GameId gameId = GameId.of("find-test-" + UUID.randomUUID());
            GoGame game = aGoGame()
                    .withGameId(gameId)
                    .withSmallBoard()
                    .build();
            gameRepository.save(game);

            // When
            Optional<GoGame> found = gameRepository.findById(gameId);

            // Then
            assertTrue(found.isPresent());
            assertEquals(gameId, found.get().getGameId());
        }

        @Test
        @DisplayName("should return empty for non-existent game")
        void shouldReturnEmptyForNonExistentGame() {
            // Given
            GameId nonExistentId = GameId.of("non-existent-" + UUID.randomUUID());

            // When
            Optional<GoGame> found = gameRepository.findById(nonExistentId);

            // Then
            assertTrue(found.isEmpty());
        }

        @Test
        @DisplayName("should preserve game state after retrieval")
        void shouldPreserveGameState() {
            // Given
            GameId gameId = GameId.of("state-test-" + UUID.randomUUID());
            ProfileId blackPlayer = aProfileId("black");
            ProfileId whitePlayer = aProfileId("white");
            GoGame game = aGoGame()
                    .withGameId(gameId)
                    .withBlackPlayer(blackPlayer)
                    .withWhitePlayer(whitePlayer)
                    .withSmallBoard()
                    .withKomi(7.5)
                    .build();
            
            game.makeMove(pos(4, 4), blackPlayer);
            game.makeMove(pos(0, 0), whitePlayer);
            gameRepository.save(game);

            // When
            Optional<GoGame> found = gameRepository.findById(gameId);

            // Then
            assertTrue(found.isPresent());
            GoGame retrieved = found.get();
            assertEquals(gameId, retrieved.getGameId());
            assertEquals(9, retrieved.getBoardSize());
            assertEquals(7.5, retrieved.getKomi());
            assertEquals(StoneColor.BLACK, retrieved.getBoard().getStoneAt(pos(4, 4)));
            assertEquals(StoneColor.WHITE, retrieved.getBoard().getStoneAt(pos(0, 0)));
        }
    }

    @Nested
    @DisplayName("Exists")
    class ExistsTests {

        @Test
        @DisplayName("should return true for existing game")
        void shouldReturnTrueForExistingGame() {
            // Given
            GameId gameId = GameId.of("exists-test-" + UUID.randomUUID());
            GoGame game = aGoGame()
                    .withGameId(gameId)
                    .build();
            gameRepository.save(game);

            // When
            boolean exists = gameRepository.exists(gameId);

            // Then
            assertTrue(exists);
        }

        @Test
        @DisplayName("should return false for non-existent game")
        void shouldReturnFalseForNonExistentGame() {
            // Given
            GameId nonExistentId = GameId.of("not-exists-" + UUID.randomUUID());

            // When
            boolean exists = gameRepository.exists(nonExistentId);

            // Then
            assertFalse(exists);
        }
    }
}
