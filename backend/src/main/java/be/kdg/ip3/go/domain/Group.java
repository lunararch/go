package be.kdg.ip3.go.domain;

import java.util.HashSet;
import java.util.Set;

public class Group {
    private final Set<Position> stones;

    public Group(Set<Position> stones) {
        this.stones = new HashSet<>(stones);
    }

    public Set<Position> getLiberties(Board board) {
        Set<Position> liberties = new HashSet<>();

        for (Position stone : stones) {
            for (Position adjacent : stone.getAdjacent()) {
                if (adjacent.isValid(board.getSize()) 
                    && board.getStoneAt(adjacent).isEmpty()) {
                    liberties.add(adjacent);
                }
            }
        }

        return liberties;
    }

    public boolean isCaptured(Board board) {
        return getLiberties(board).isEmpty();
    }

    public Set<Position> getStones() {
        return new HashSet<>(stones);
    }

    public int size() {
        return stones.size();
    }
}
