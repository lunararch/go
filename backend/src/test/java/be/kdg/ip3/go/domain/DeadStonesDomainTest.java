package be.kdg.ip3.go.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static be.kdg.ip3.go.testutil.TestDataBuilder.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DeadStones Domain Tests")
class DeadStonesDomainTest {

    @Nested
    @DisplayName("Initialization")
    class InitializationTests {

        @Test
        @DisplayName("should start with no dead stones")
        void shouldStartWithNoDeadStones() {
            // When
            DeadStones deadStones = new DeadStones();

            // Then
            assertEquals(0, deadStones.count());
            assertTrue(deadStones.getDeadPositions().isEmpty());
        }

        @Test
        @DisplayName("should initialize with existing dead positions")
        void shouldInitializeWithExistingDeadPositions() {
            // Given
            Set<Position> positions = Set.of(pos(0, 0), pos(1, 1));
            
            // When
            DeadStones deadStones = new DeadStones(positions);

            // Then
            assertEquals(2, deadStones.count());
            assertTrue(deadStones.isDead(pos(0, 0)));
            assertTrue(deadStones.isDead(pos(1, 1)));
        }
    }

    @Nested
    @DisplayName("Marking Stones")
    class MarkingStonesTests {

        @Test
        @DisplayName("should mark stone as dead")
        void shouldMarkStoneAsDead() {
            // Given
            DeadStones deadStones = new DeadStones();

            // When
            deadStones.markAsDead(pos(4, 4));

            // Then
            assertTrue(deadStones.isDead(pos(4, 4)));
            assertEquals(1, deadStones.count());
        }

        @Test
        @DisplayName("should mark stone as alive")
        void shouldMarkStoneAsAlive() {
            // Given
            DeadStones deadStones = new DeadStones();
            deadStones.markAsDead(pos(4, 4));

            // When
            deadStones.markAsAlive(pos(4, 4));

            // Then
            assertFalse(deadStones.isDead(pos(4, 4)));
            assertEquals(0, deadStones.count());
        }

        @Test
        @DisplayName("should toggle dead status")
        void shouldToggleDeadStatus() {
            // Given
            DeadStones deadStones = new DeadStones();

            // When
            deadStones.toggle(pos(4, 4));
            
            // Then
            assertTrue(deadStones.isDead(pos(4, 4)));

            // When
            deadStones.toggle(pos(4, 4));
            
            // Then
            assertFalse(deadStones.isDead(pos(4, 4)));
        }

        @Test
        @DisplayName("should mark multiple stones as dead")
        void shouldMarkMultipleStonesAsDead() {
            // Given
            DeadStones deadStones = new DeadStones();

            // When
            deadStones.markAsDead(pos(0, 0));
            deadStones.markAsDead(pos(1, 1));
            deadStones.markAsDead(pos(2, 2));

            // Then
            assertEquals(3, deadStones.count());
            assertTrue(deadStones.isDead(pos(0, 0)));
            assertTrue(deadStones.isDead(pos(1, 1)));
            assertTrue(deadStones.isDead(pos(2, 2)));
        }
    }

    @Nested
    @DisplayName("Querying Dead Stones")
    class QueryingTests {

        @Test
        @DisplayName("should check if position is dead")
        void shouldCheckIfPositionIsDead() {
            // Given
            DeadStones deadStones = new DeadStones();
            deadStones.markAsDead(pos(4, 4));

            // Then
            assertTrue(deadStones.isDead(pos(4, 4)));
            assertFalse(deadStones.isDead(pos(0, 0)));
        }

        @Test
        @DisplayName("should return all dead positions")
        void shouldReturnAllDeadPositions() {
            // Given
            DeadStones deadStones = new DeadStones();
            deadStones.markAsDead(pos(0, 0));
            deadStones.markAsDead(pos(1, 1));

            // When
            Set<Position> positions = deadStones.getDeadPositions();

            // Then
            assertEquals(2, positions.size());
            assertTrue(positions.contains(pos(0, 0)));
            assertTrue(positions.contains(pos(1, 1)));
        }
    }

    @Nested
    @DisplayName("Clear")
    class ClearTests {

        @Test
        @DisplayName("should clear all dead stones")
        void shouldClearAllDeadStones() {
            // Given
            DeadStones deadStones = new DeadStones();
            deadStones.markAsDead(pos(0, 0));
            deadStones.markAsDead(pos(1, 1));
            deadStones.markAsDead(pos(2, 2));

            // When
            deadStones.clear();

            // Then
            assertEquals(0, deadStones.count());
            assertFalse(deadStones.isDead(pos(0, 0)));
        }
    }

    @Nested
    @DisplayName("Immutability of Returned Collections")
    class ImmutabilityTests {

        @Test
        @DisplayName("should return defensive copy of dead positions")
        void shouldReturnDefensiveCopyOfDeadPositions() {
            // Given
            DeadStones deadStones = new DeadStones();
            deadStones.markAsDead(pos(0, 0));

            // When
            Set<Position> firstCall = deadStones.getDeadPositions();
            deadStones.markAsDead(pos(1, 1));
            Set<Position> secondCall = deadStones.getDeadPositions();

            // Then
            assertEquals(1, firstCall.size());
            assertEquals(2, secondCall.size());
        }
    }
}
