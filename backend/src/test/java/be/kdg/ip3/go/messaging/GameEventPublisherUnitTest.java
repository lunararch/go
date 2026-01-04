package be.kdg.ip3.go.messaging;

import be.kdg.ip3.go.messaging.events.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("GameEventPublisher Unit Tests")
class GameEventPublisherUnitTest {

    private GameEventPublisher publisher;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @Captor
    private ArgumentCaptor<String> exchangeCaptor;

    @Captor
    private ArgumentCaptor<String> routingKeyCaptor;

    @Captor
    private ArgumentCaptor<Object> messageCaptor;

    @BeforeEach
    void setUp() {
        publisher = new GameEventPublisher(rabbitTemplate);
    }

    @Nested
    @DisplayName("Publish Game Started")
    class PublishGameStartedTests {

        @Test
        @DisplayName("should publish game started event with correct routing key")
        void shouldPublishGameStartedEventWithCorrectRoutingKey() {
            // Given
            GameStartedEvent event = new GameStartedEvent(
                    UUID.randomUUID().toString(),
                    "go",
                    "black-player-id",
                    "white-player-id"
            );

            // When
            publisher.publishGameStarted(event);

            // Then
            verify(rabbitTemplate).convertAndSend(
                    eq(RabbitMQConfig.GAME_EVENTS_EXCHANGE),
                    eq(RabbitMQConfig.ROUTING_KEY_GAME_STARTED),
                    eq(event)
            );
        }
    }

    @Nested
    @DisplayName("Publish Move Made")
    class PublishMoveMadeTests {

        @Test
        @DisplayName("should publish move made event")
        void shouldPublishMoveMadeEvent() {
            // Given
            MoveMadeEvent event = new MoveMadeEvent(
                    UUID.randomUUID().toString(),
                    "player-id",
                    4, 4,
                    "BLACK",
                    0
            );

            // When
            publisher.publishMoveMade(event);

            // Then
            verify(rabbitTemplate).convertAndSend(
                    eq(RabbitMQConfig.GAME_EVENTS_EXCHANGE),
                    eq(RabbitMQConfig.ROUTING_KEY_MOVE_MADE),
                    eq(event)
            );
        }

        @Test
        @DisplayName("should include capture count in move event")
        void shouldIncludeCaptureCountInMoveEvent() {
            // Given
            MoveMadeEvent event = new MoveMadeEvent(
                    UUID.randomUUID().toString(),
                    "player-id",
                    2, 3,
                    "WHITE",
                    5
            );

            // When
            publisher.publishMoveMade(event);

            // Then
            verify(rabbitTemplate).convertAndSend(
                    exchangeCaptor.capture(),
                    routingKeyCaptor.capture(),
                    messageCaptor.capture()
            );
            
            MoveMadeEvent capturedEvent = (MoveMadeEvent) messageCaptor.getValue();
            assertEquals(5, capturedEvent.getCapturedStones());
        }
    }

    @Nested
    @DisplayName("Publish Pass Made")
    class PublishPassMadeTests {

        @Test
        @DisplayName("should publish pass made event")
        void shouldPublishPassMadeEvent() {
            // Given
            PassMadeEvent event = new PassMadeEvent(
                    UUID.randomUUID().toString(),
                    "player-id",
                    "BLACK",
                    1,
                    false
            );

            // When
            publisher.publishPassMade(event);

            // Then
            verify(rabbitTemplate).convertAndSend(
                    eq(RabbitMQConfig.GAME_EVENTS_EXCHANGE),
                    eq(RabbitMQConfig.ROUTING_KEY_PASS_MADE),
                    eq(event)
            );
        }

        @Test
        @DisplayName("should indicate scoring phase entry")
        void shouldIndicateScoringPhaseEntry() {
            // Given
            PassMadeEvent event = new PassMadeEvent(
                    UUID.randomUUID().toString(),
                    "player-id",
                    "WHITE",
                    2,
                    true
            );

            // When
            publisher.publishPassMade(event);

            // Then
            verify(rabbitTemplate).convertAndSend(
                    exchangeCaptor.capture(),
                    routingKeyCaptor.capture(),
                    messageCaptor.capture()
            );
            
            PassMadeEvent capturedEvent = (PassMadeEvent) messageCaptor.getValue();
            assertTrue(capturedEvent.isGameEnteredScoringPhase());
            assertEquals(2, capturedEvent.getConsecutivePasses());
        }
    }

    @Nested
    @DisplayName("Publish Game Ended")
    class PublishGameEndedTests {

        @Test
        @DisplayName("should publish game ended event with winner")
        void shouldPublishGameEndedEventWithWinner() {
            // Given
            GameEndedEvent event = new GameEndedEvent(
                    UUID.randomUUID().toString(),
                    "black-player-id",
                    "white-player-id",
                    "WIN"
            );

            // When
            publisher.publishGameEnded(event);

            // Then
            verify(rabbitTemplate).convertAndSend(
                    eq(RabbitMQConfig.GAME_EVENTS_EXCHANGE),
                    eq(RabbitMQConfig.ROUTING_KEY_GAME_ENDED),
                    eq(event)
            );
        }
    }

    @Nested
    @DisplayName("Publish Game Registered")
    class PublishGameRegisteredTests {

        @Test
        @DisplayName("should publish game registered message")
        void shouldPublishGameRegisteredMessage() {
            // Given
            GameRegisteredMessage message = new GameRegisteredMessage(
                    "Go",
                    "Classic strategy board game",
                    "1.0.0",
                    "http://localhost:3000/go",
                    "http://localhost:3000/go/picture.png",
                    List.of(),
                    "Standard Go rules"
            );

            // When
            publisher.publishGameRegistered(message);

            // Then
            verify(rabbitTemplate).convertAndSend(
                    eq(RabbitMQConfig.GAME_EVENTS_EXCHANGE),
                    eq(RabbitMQConfig.ROUTING_KEY_GAME_REGISTERED),
                    eq(message)
            );
        }
    }

    @Nested
    @DisplayName("Publish Achievement Acquired")
    class PublishAchievementAcquiredTests {

        @Test
        @DisplayName("should publish achievement acquired event")
        void shouldPublishAchievementAcquiredEvent() {
            // Given
            AchievementAcquiredEvent event = new AchievementAcquiredEvent(
                    "player-123",
                    "FIRST_CAPTURE",
                    "go",
                    "game-456"
            );

            // When
            publisher.publishAchievementAcquired(event);

            // Then
            verify(rabbitTemplate).convertAndSend(
                    eq(RabbitMQConfig.GAME_EVENTS_EXCHANGE),
                    eq(RabbitMQConfig.ROUTING_KEY_ACHIEVEMENT_ACQUIRED),
                    eq(event)
            );
        }
    }

    @Nested
    @DisplayName("Error Handling")
    class ErrorHandlingTests {

        @Test
        @DisplayName("should propagate RabbitMQ exception")
        void shouldPropagateRabbitMQException() {
            // Given
            GameStartedEvent event = new GameStartedEvent(
                    UUID.randomUUID().toString(),
                    "go",
                    "black",
                    "white"
            );
            doThrow(new RuntimeException("Connection failed"))
                    .when(rabbitTemplate).convertAndSend(anyString(), anyString(), any(Object.class));

            // When/Then
            assertThrows(RuntimeException.class, () -> publisher.publishGameStarted(event));
        }
    }
}
