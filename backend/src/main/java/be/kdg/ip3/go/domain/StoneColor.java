package be.kdg.ip3.go.domain;

public enum StoneColor {
    BLACK,
    WHITE,
    EMPTY;

    public boolean isEmpty() {
        return this == EMPTY;
    }

    public StoneColor opposite() {
        return switch (this) {
            case BLACK -> WHITE;
            case WHITE -> BLACK;
            case EMPTY -> throw new IllegalStateException("Empty has no opposite");
        };
    }
}
