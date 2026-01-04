package be.kdg.ip3.go.api;

import be.kdg.ip3.go.ai.MockAiPlayer;
import be.kdg.ip3.go.api.dto.AiGameStateRequest;
import be.kdg.ip3.go.api.dto.AiMoveResponse;
import be.kdg.ip3.go.application.GoGameService;
import be.kdg.ip3.go.domain.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static be.kdg.ip3.go.testutil.TestDataBuilder.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("GoAiController Unit Tests")
class GoAiControllerUnitTest {

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @Mock
    private GoGameService goGameService;

    @Mock
    private MockAiPlayer mockAiPlayer;

    @BeforeEach
    void setUp() {
        GoAiController controller = new GoAiController(goGameService, mockAiPlayer);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
        objectMapper = new ObjectMapper();
    }

    @Nested
    @DisplayName("Get AI Game State")
    class GetAiGameStateTests {

        @Test
        @DisplayName("should return AI-friendly game state")
        void shouldReturnAiFriendlyGameState() throws Exception {
            // Given
            GameId gameId = aGameId();
            GoGame game = aGoGame().withGameId(gameId).withSmallBoard().build();
            when(goGameService.findById(gameId)).thenReturn(game);

            // When/Then
            mockMvc.perform(get("/api/go_game/ai/games/{gameId}/state", gameId.id()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.gameId").value(gameId.id()))
                    .andExpect(jsonPath("$.gameName").value("go"))
                    .andExpect(jsonPath("$.boardSize").value(9))
                    .andExpect(jsonPath("$.currentPlayer").value("BLACK"));
        }

        @Test
        @DisplayName("should strip lobby prefix from game ID")
        void shouldStripLobbyPrefixFromGameId() throws Exception {
            // Given
            GameId gameId = aGameId();
            String lobbyGameId = "lobby-" + gameId.id();
            GoGame game = aGoGame().withGameId(gameId).build();
            when(goGameService.findById(gameId)).thenReturn(game);

            // When/Then
            mockMvc.perform(get("/api/go_game/ai/games/{gameId}/state", lobbyGameId))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.gameId").value(gameId.id()));
        }
    }

    @Nested
    @DisplayName("Suggest Move")
    class SuggestMoveTests {

        @Test
        @DisplayName("should suggest a move from AI")
        void shouldSuggestMoveFromAi() throws Exception {
            // Given
            GameId gameId = aGameId();
            GoGame game = aGoGame().withGameId(gameId).withSmallBoard().build();
            when(goGameService.findById(gameId)).thenReturn(game);

            AiMoveResponse aiResponse = AiMoveResponse.move(4, 4, 0.85, "Best move based on territory analysis");
            when(mockAiPlayer.generateMoveFromJson(any(AiGameStateRequest.class)))
                    .thenReturn(aiResponse);

            // When/Then
            mockMvc.perform(post("/api/go_game/ai/games/{gameId}/suggest-move", gameId.id()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.move.row").value(4))
                    .andExpect(jsonPath("$.move.col").value(4))
                    .andExpect(jsonPath("$.pass").value(false))
                    .andExpect(jsonPath("$.confidence").value(0.85));
        }

        @Test
        @DisplayName("should suggest pass when appropriate")
        void shouldSuggestPassWhenAppropriate() throws Exception {
            // Given
            GameId gameId = aGameId();
            GoGame game = aGoGame().withGameId(gameId).build();
            when(goGameService.findById(gameId)).thenReturn(game);

            AiMoveResponse passResponse = AiMoveResponse.pass("No good moves available");
            when(mockAiPlayer.generateMoveFromJson(any(AiGameStateRequest.class)))
                    .thenReturn(passResponse);

            // When/Then
            mockMvc.perform(post("/api/go_game/ai/games/{gameId}/suggest-move", gameId.id()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.pass").value(true));
        }
    }
}
