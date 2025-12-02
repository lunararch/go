package be.kdg.ip3.go.domain;

import java.util.HashSet;
import java.util.Set;

public class DeadStones {
    private final Set<Position> deadPositions;

    public DeadStones() {
        this.deadPositions = new HashSet<>();
    }

    public DeadStones(Set<Position> deadPositions) {
        this.deadPositions = new HashSet<>(deadPositions);
    }

    public void markAsDead(Position position) {
        deadPositions.add(position);
    }

    public void markAsAlive(Position position) {
        deadPositions.remove(position);
    }

    public void toggle(Position position) {
        if (deadPositions.contains(position)) {
            deadPositions.remove(position);
        } else {
            deadPositions.add(position);
        }
    }

    public boolean isDead(Position position) {
        return deadPositions.contains(position);
    }

    public Set<Position> getDeadPositions() {
        return new HashSet<>(deadPositions);
    }

    public void clear() {
        deadPositions.clear();
    }

    public int count() {
        return deadPositions.size();
    }
}
