package be.kdg.ip3.go.domain;

import org.jmolecules.ddd.annotation.ValueObject;

import java.io.Serializable;
import java.util.UUID;

@ValueObject
public record GameId(String id) implements Serializable {
    
    public GameId {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Game ID cannot be null or blank");
        }
    }

    public static GameId generate() {
        return new GameId(UUID.randomUUID().toString());
    }

    public static GameId of(String id) {
        return new GameId(id);
    }

    @Override
    public String toString() {
        return id;
    }
}
