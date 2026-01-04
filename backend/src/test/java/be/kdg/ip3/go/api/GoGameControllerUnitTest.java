package be.kdg.ip3.go.api;

import be.kdg.ip3.go.application.GoAchievementService;
import be.kdg.ip3.go.application.GoAIService;
import be.kdg.ip3.go.application.GoGameService;
import be.kdg.ip3.go.domain.*;
import be.kdg.ip3.go.shared.ProfileId;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Map;
import java.util.Set;

import static be.kdg.ip3.go.testutil.TestDataBuilder.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("GoGameController Unit Tests")
class GoGameControllerUnitTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private GoGameService goGameService;

    @Mock
    private GoAIService goAIService;

    @Mock
    private GoAchievementService achievementService;

    @BeforeEach
    void setUp() {
        GoGameController controller = new GoGameController(goGameService, goAIService, achievementService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
        objectMapper = new ObjectMapper();
    }

    @Nested
    @DisplayName("Create Game")
    class CreateGameTests {

        @Test
        @DisplayName("should create a new game with valid request")
        void shouldCreateNewGameWithValidRequest() throws Exception {
            // Given
            ProfileId black = aProfileId("black");
            ProfileId white = aProfileId("white");
            GoGame game = aGoGame()
                    .withBlackPlayer(black)
                    .withWhitePlayer(white)
                    .withSmallBoard()
                    .build();

            when(goGameService.createGame(any(), any(), any(), anyInt(), anyDouble(), anyInt()))
                    .thenReturn(game);

            String requestBody = """
                {
                    "blackPlayerId": "%s",
                    "whitePlayerId": "%s",
                    "boardSize": 9,
                    "komi": 6.5,
                    "timeControlMinutes": 30
                }
                """.formatted(black.id(), white.id());

            // When/Then
            mockMvc.perform(post("/api/go_game")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.gameId").exists())
                    .andExpect(jsonPath("$.boardSize").value(9))
                    .andExpect(jsonPath("$.status").value("IN_PROGRESS"));
        }

        @Test
        @DisplayName("should create game with specific game ID")
        void shouldCreateGameWithSpecificGameId() throws Exception {
            // Given
            GameId gameId = aGameId();
            ProfileId black = aProfileId("black");
            ProfileId white = aProfileId("white");
            GoGame game = aGoGame()
                    .withGameId(gameId)
                    .withBlackPlayer(black)
                    .withWhitePlayer(white)
                    .build();

            when(goGameService.createGame(eq(gameId), any(), any(), anyInt(), anyDouble(), anyInt()))
                    .thenReturn(game);

            String requestBody = """
                {
                    "gameId": "%s",
                    "blackPlayerId": "%s",
                    "whitePlayerId": "%s",
                    "boardSize": 9,
                    "komi": 6.5,
                    "timeControlMinutes": 30
                }
                """.formatted(gameId.id(), black.id(), white.id());

            // When/Then
            mockMvc.perform(post("/api/go_game")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.gameId").value(gameId.id()));
        }
    }

    @Nested
    @DisplayName("Get Game")
    class GetGameTests {

        @Test
        @DisplayName("should get game by ID")
        void shouldGetGameById() throws Exception {
            // Given
            GameId gameId = aGameId();
            GoGame game = aGoGame().withGameId(gameId).withSmallBoard().build();
            when(goGameService.findById(gameId)).thenReturn(game);

            // When/Then
            mockMvc.perform(get("/api/go_game/games/{gameId}", gameId.id()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.gameId").value(gameId.id()))
                    .andExpect(jsonPath("$.boardSize").value(9))
                    .andExpect(jsonPath("$.currentPlayer").value("BLACK"));
        }

        @Test
        @DisplayName("should get game state with achievements")
        void shouldGetGameStateWithAchievements() throws Exception {
            // Given
            GameId gameId = aGameId();
            GoGame game = aGoGame().withGameId(gameId).build();
            when(goGameService.findById(gameId)).thenReturn(game);
            when(achievementService.getAndClearNewAchievements(gameId.id()))
                    .thenReturn(Map.of("player1", Set.of("FIRST_MOVE")));

            // When/Then
            mockMvc.perform(get("/api/go_game/games/{gameId}/state", gameId.id()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.gameId").value(gameId.id()))
                    .andExpect(jsonPath("$.newAchievements.player1[0]").value("FIRST_MOVE"));
        }
    }

    @Nested
    @DisplayName("Make Move")
    class MakeMoveTests {

        @Test
        @DisplayName("should make a valid move")
        void shouldMakeValidMove() throws Exception {
            // Given
            GameId gameId = aGameId();
            GoGame game = aGoGame().withGameId(gameId).withSmallBoard().build();
            game.makeMoveInternal(pos(4, 4));
            when(goGameService.makeMove(eq(gameId), any(Position.class))).thenReturn(game);

            String requestBody = """
                {
                    "row": 4,
                    "col": 4
                }
                """;

            // When/Then
            mockMvc.perform(post("/api/go_game/games/{gameId}/moves", gameId.id())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.gameId").value(gameId.id()));
        }

        @Test
        @DisplayName("should reject invalid move coordinates")
        void shouldRejectInvalidMoveCoordinates() throws Exception {
            // Given
            GameId gameId = aGameId();

            String requestBody = """
                {
                    "row": 100,
                    "col": 100
                }
                """;

            // When/Then
            mockMvc.perform(post("/api/go_game/games/{gameId}/moves", gameId.id())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(requestBody))
                    .andExpect(status().isBadRequest());
        }
    }

    @Nested
    @DisplayName("Pass")
    class PassTests {

        @Test
        @DisplayName("should allow player to pass")
        void shouldAllowPlayerToPass() throws Exception {
            // Given
            GameId gameId = aGameId();
            GoGame game = aGoGame().withGameId(gameId).build();
            game.passInternal();
            when(goGameService.pass(gameId)).thenReturn(game);

            // When/Then
            mockMvc.perform(post("/api/go_game/games/{gameId}/pass", gameId.id()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.gameId").value(gameId.id()))
                    .andExpect(jsonPath("$.consecutivePasses").value(1));
        }
    }

    @Nested
    @DisplayName("Resume Game")
    class ResumeGameTests {

        @Test
        @DisplayName("should resume game from scoring phase")
        void shouldResumeGameFromScoringPhase() throws Exception {
            // Given
            GameId gameId = aGameId();
            GoGame game = aGoGame().withGameId(gameId).build();
            when(goGameService.resumeGame(gameId)).thenReturn(game);

            // When/Then
            mockMvc.perform(post("/api/go_game/games/{gameId}/resume", gameId.id()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.gameId").value(gameId.id()));
        }
    }
}
