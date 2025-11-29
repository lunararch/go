package be.kdg.ip3.go.domain;

import org.jmolecules.ddd.annotation.ValueObject;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@ValueObject
public record Position(int row, int col) implements Serializable {
    
    public Position {
    }

    public static Position of(int row, int col) {
        return new Position(row, col);
    }

    public boolean isValid(int boardSize) {
        return row >= 0 && row < boardSize && col >= 0 && col < boardSize;
    }

    public List<Position> getValidAdjacent(int boardSize) {
        List<Position> adjacent = new ArrayList<>(4);
        if (row > 0) adjacent.add(Position.of(row - 1, col));
        if (row < boardSize - 1) adjacent.add(Position.of(row + 1, col));
        if (col > 0) adjacent.add(Position.of(row, col - 1));
        if (col < boardSize - 1) adjacent.add(Position.of(row, col + 1));
        return adjacent;
    }

    public Position[] getAdjacent() {
        return new Position[]{
            Position.of(row - 1, col),
            Position.of(row + 1, col),
            Position.of(row, col - 1),
            Position.of(row, col + 1)
        };
    }

    @Override
    public String toString() {
        char colChar = (char) ('A' + col + (col >= 8 ? 1 : 0));
        return colChar + String.valueOf(row + 1);
    }
}
