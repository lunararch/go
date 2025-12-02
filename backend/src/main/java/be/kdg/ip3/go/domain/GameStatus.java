package be.kdg.ip3.go.domain;

public enum GameStatus {
    IN_PROGRESS,
    SCORING,
    BLACK_WON,
    WHITE_WON,
    DRAW,
    RESIGNED;

    public boolean isFinished() {
        return this != IN_PROGRESS && this != SCORING;
    }

    public boolean isInScoringPhase() {
        return this == SCORING;
    }

    public boolean isPlayable() {
        return this == IN_PROGRESS;
    }
}
