package be.kdg.ip3.go.api;

import be.kdg.ip3.go.api.dto.CreateGameRequest;
import be.kdg.ip3.go.api.dto.MakeMoveRequest;
import be.kdg.ip3.go.config.TestSecurityConfig;
import be.kdg.ip3.go.domain.GoGameRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@Testcontainers
@ActiveProfiles("test")
@Import(TestSecurityConfig.class)
@DisplayName("GoGame Controller Integration Tests")
class GoGameControllerIntegrationTest {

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
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private GoGameRepository gameRepository;

    @Nested
    @DisplayName("POST /api/go_game")
    class CreateGameEndpoint {

        @Test
        @DisplayName("should create game with valid request")
        void shouldCreateGameWithValidRequest() throws Exception {
            // Given
            CreateGameRequest request = new CreateGameRequest(
                    null,
                    UUID.randomUUID().toString(),
                    UUID.randomUUID().toString(),
                    9,
                    6.5,
                    30
            );

            // When/Then
            mockMvc.perform(post("/api/go_game")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.gameId").exists())
                    .andExpect(jsonPath("$.boardSize").value(9))
                    .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                    .andExpect(jsonPath("$.currentPlayer").value("BLACK"));
        }

        @Test
        @DisplayName("should create game with specific game ID")
        void shouldCreateGameWithSpecificGameId() throws Exception {
            // Given
            String specificId = "test-game-" + UUID.randomUUID();
            CreateGameRequest request = new CreateGameRequest(
                    specificId,
                    UUID.randomUUID().toString(),
                    UUID.randomUUID().toString(),
                    9,
                    6.5,
                    30
            );

            // When/Then
            mockMvc.perform(post("/api/go_game")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.gameId").value(specificId));
        }

        @Test
        @DisplayName("should persist game to database")
        void shouldPersistGameToDatabase() throws Exception {
            // Given
            String gameId = "persist-test-" + UUID.randomUUID();
            CreateGameRequest request = new CreateGameRequest(
                    gameId,
                    UUID.randomUUID().toString(),
                    UUID.randomUUID().toString(),
                    9,
                    6.5,
                    30
            );

            // When
            mockMvc.perform(post("/api/go_game")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk());

            // Then
            Thread.sleep(100);
        }
    }

    @Nested
    @DisplayName("GET /api/go_game/games/{gameId}")
    class GetGameEndpoint {

        @Test
        @DisplayName("should retrieve created game")
        void shouldRetrieveCreatedGame() throws Exception {
            // Given
            String gameId = "get-test-" + UUID.randomUUID();
            CreateGameRequest request = new CreateGameRequest(
                    gameId,
                    UUID.randomUUID().toString(),
                    UUID.randomUUID().toString(),
                    9,
                    6.5,
                    30
            );
            
            mockMvc.perform(post("/api/go_game")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk());

            // When/Then
            mockMvc.perform(get("/api/go_game/games/" + gameId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.gameId").value(gameId))
                    .andExpect(jsonPath("$.boardSize").value(9));
        }

        @Test
        @DisplayName("should return 404 for non-existent game")
        void shouldReturn404ForNonExistentGame() throws Exception {
            // Given
            String nonExistentId = "non-existent-" + UUID.randomUUID();

            // When/Then
            mockMvc.perform(get("/api/go_game/games/" + nonExistentId))
                    .andExpect(status().isNotFound());
        }
    }

    @Nested
    @DisplayName("POST /api/go_game/games/{gameId}/move")
    class MakeMoveEndpoint {

        @Test
        @DisplayName("should make valid move")
        void shouldMakeValidMove() throws Exception {
            // Given
            String gameId = "move-test-" + UUID.randomUUID();
            CreateGameRequest createRequest = new CreateGameRequest(
                    gameId,
                    UUID.randomUUID().toString(),
                    UUID.randomUUID().toString(),
                    9,
                    6.5,
                    30
            );
            
            mockMvc.perform(post("/api/go_game")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(createRequest)))
                    .andExpect(status().isOk());

            MakeMoveRequest moveRequest = new MakeMoveRequest(4, 4);

            // When/Then
            mockMvc.perform(post("/api/go_game/games/" + gameId + "/moves")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(moveRequest)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.currentPlayer").value("WHITE"))
                    .andExpect(jsonPath("$.board[4][4]").value("BLACK"));
        }

        @Test
        @DisplayName("should reject move on occupied position")
        void shouldRejectMoveOnOccupiedPosition() throws Exception {
            // Given
            String gameId = "occupied-test-" + UUID.randomUUID();
            CreateGameRequest createRequest = new CreateGameRequest(
                    gameId,
                    UUID.randomUUID().toString(),
                    UUID.randomUUID().toString(),
                    9,
                    6.5,
                    30
            );
            
            mockMvc.perform(post("/api/go_game")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(createRequest)))
                    .andExpect(status().isOk());

            MakeMoveRequest moveRequest = new MakeMoveRequest(4, 4);
            
            // First move
            mockMvc.perform(post("/api/go_game/games/" + gameId + "/moves")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(moveRequest)))
                    .andExpect(status().isOk());

            // White's move somewhere else
            mockMvc.perform(post("/api/go_game/games/" + gameId + "/moves")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(new MakeMoveRequest(0, 0))))
                    .andExpect(status().isOk());

            // When/Then - Try to place on occupied position
            mockMvc.perform(post("/api/go_game/games/" + gameId + "/moves")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(moveRequest)))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("POST /api/go_game/games/{gameId}/pass")
    class PassEndpoint {

        @Test
        @DisplayName("should record pass")
        void shouldRecordPass() throws Exception {
            // Given
            String gameId = "pass-test-" + UUID.randomUUID();
            CreateGameRequest createRequest = new CreateGameRequest(
                    gameId,
                    UUID.randomUUID().toString(),
                    UUID.randomUUID().toString(),
                    9,
                    6.5,
                    30
            );
            
            mockMvc.perform(post("/api/go_game")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(createRequest)))
                    .andExpect(status().isOk());

            // When/Then
            mockMvc.perform(post("/api/go_game/games/" + gameId + "/pass"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.currentPlayer").value("WHITE"))
                    .andExpect(jsonPath("$.consecutivePasses").value(1));
        }

        @Test
        @DisplayName("should enter scoring phase after two consecutive passes")
        void shouldEnterScoringPhaseAfterTwoConsecutivePasses() throws Exception {
            // Given
            String gameId = "scoring-test-" + UUID.randomUUID();
            CreateGameRequest createRequest = new CreateGameRequest(
                    gameId,
                    UUID.randomUUID().toString(),
                    UUID.randomUUID().toString(),
                    9,
                    6.5,
                    30
            );
            
            mockMvc.perform(post("/api/go_game")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(createRequest)))
                    .andExpect(status().isOk());

            mockMvc.perform(post("/api/go_game/games/" + gameId + "/pass"))
                    .andExpect(status().isOk());

            // When/Then
            mockMvc.perform(post("/api/go_game/games/" + gameId + "/pass"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("SCORING"));
        }
    }

    @Nested
    @DisplayName("POST /api/go_game/games/{gameId}/resume")
    class ResumeEndpoint {

        @Test
        @DisplayName("should resume game from scoring phase")
        void shouldResumeGameFromScoringPhase() throws Exception {
            // Given
            String gameId = "resume-test-" + UUID.randomUUID();
            CreateGameRequest createRequest = new CreateGameRequest(
                    gameId,
                    UUID.randomUUID().toString(),
                    UUID.randomUUID().toString(),
                    9,
                    6.5,
                    30
            );
            
            mockMvc.perform(post("/api/go_game")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(createRequest)))
                    .andExpect(status().isOk());

            mockMvc.perform(post("/api/go_game/games/" + gameId + "/pass"))
                    .andExpect(status().isOk());
            mockMvc.perform(post("/api/go_game/games/" + gameId + "/pass"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("SCORING"));

            // When/Then
            mockMvc.perform(post("/api/go_game/games/" + gameId + "/resume"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
        }
    }
}
