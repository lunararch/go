package be.kdg.ip3.go.testutil;

import be.kdg.ip3.go.domain.*;
import be.kdg.ip3.go.shared.ProfileId;

import java.util.UUID;

public class TestDataBuilder {

    // GoGame Builders

    public static GoGameBuilder aGoGame() {
        return new GoGameBuilder();
    }

    public static class GoGameBuilder {
        private GameId gameId = GameId.generate();
        private ProfileId blackPlayerId = ProfileId.generate();
        private ProfileId whitePlayerId = ProfileId.generate();
        private int boardSize = Board.SMALL_SIZE;
        private double komi = 6.5;
        private int timeControlMinutes = 30;

        public GoGameBuilder withGameId(GameId gameId) {
            this.gameId = gameId;
            return this;
        }

        public GoGameBuilder withBlackPlayer(ProfileId blackPlayerId) {
            this.blackPlayerId = blackPlayerId;
            return this;
        }

        public GoGameBuilder withWhitePlayer(ProfileId whitePlayerId) {
            this.whitePlayerId = whitePlayerId;
            return this;
        }

        public GoGameBuilder withBoardSize(int boardSize) {
            this.boardSize = boardSize;
            return this;
        }

        public GoGameBuilder withSmallBoard() {
            this.boardSize = Board.SMALL_SIZE;
            return this;
        }

        public GoGameBuilder withMediumBoard() {
            this.boardSize = Board.MEDIUM_SIZE;
            return this;
        }

        public GoGameBuilder withStandardBoard() {
            this.boardSize = Board.STANDARD_SIZE;
            return this;
        }

        public GoGameBuilder withKomi(double komi) {
            this.komi = komi;
            return this;
        }

        public GoGameBuilder withTimeControl(int minutes) {
            this.timeControlMinutes = minutes;
            return this;
        }

        public GoGame build() {
            return new GoGame(gameId, blackPlayerId, whitePlayerId, boardSize, komi, timeControlMinutes);
        }
    }

    // Board Builders

    public static BoardBuilder aBoard() {
        return new BoardBuilder();
    }

    public static class BoardBuilder {
        private int size = Board.SMALL_SIZE;

        public BoardBuilder withSize(int size) {
            this.size = size;
            return this;
        }

        public BoardBuilder small() {
            this.size = Board.SMALL_SIZE;
            return this;
        }

        public BoardBuilder medium() {
            this.size = Board.MEDIUM_SIZE;
            return this;
        }

        public BoardBuilder standard() {
            this.size = Board.STANDARD_SIZE;
            return this;
        }

        public Board build() {
            return new Board(size);
        }
    }

    // Position Helpers

    public static Position pos(int row, int col) {
        return Position.of(row, col);
    }

    public static Position center(int boardSize) {
        int center = boardSize / 2;
        return Position.of(center, center);
    }

    public static Position corner() {
        return Position.of(0, 0);
    }

    public static Position edge(int boardSize) {
        return Position.of(0, boardSize / 2);
    }

    // ProfileId Helpers

    public static ProfileId aProfileId() {
        return ProfileId.generate();
    }

    public static ProfileId aProfileId(String name) {
        return ProfileId.of(name + "-" + UUID.randomUUID().toString().substring(0, 8));
    }

    // GameId Helpers

    public static GameId aGameId() {
        return GameId.generate();
    }
}
