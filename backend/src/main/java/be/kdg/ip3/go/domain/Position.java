package be.kdg.ip3.go.domain;

import org.jmolecules.ddd.annotation.ValueObject;

import java.io.Serializable;

@ValueObject
public record Position(int row, int col) implements Serializable {
    
    public Position {
        if (row < 0 || col < 0) {
            throw new IllegalArgumentException("Row and col must be non-negative");
        }
    }

    public static Position of(int row, int col) {
        return new Position(row, col);
    }

    public boolean isValid(int boardSize) {
        return row >= 0 && row < boardSize && col >= 0 && col < boardSize;
    }

    public Position[] getAdjacent() {
        return new Position[]{
            Position.of(row - 1, col), // up
            Position.of(row + 1, col), // down
            Position.of(row, col - 1), // left
            Position.of(row, col + 1)  // right
        };
    }

    @Override
    public String toString() {
        char colChar = (char) ('A' + col + (col >= 8 ? 1 : 0));
        return colChar + String.valueOf(row + 1);
    }
}
