package be.kdg.ip3.go.shared;

import java.io.Serializable;
import java.util.UUID;

public record RegistrationId(String id) implements Serializable {
    public RegistrationId {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Game ID cannot be null or blank");
        }
    }

    public static RegistrationId generate() {return new RegistrationId(UUID.randomUUID().toString());}

    public static RegistrationId of(String id) {return new RegistrationId(id);}

    @Override
    public String toString() {
        return id;
    }
}
