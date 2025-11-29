package be.kdg.ip3.go.domain;

public enum GameStatus {
    IN_PROGRESS,
    BLACK_WON,
    WHITE_WON,
    DRAW,
    RESIGNED;

    public boolean isFinished() {
        return this != IN_PROGRESS;
    }
}
