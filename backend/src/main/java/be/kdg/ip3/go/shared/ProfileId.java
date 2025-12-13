package be.kdg.ip3.go.shared;

import org.springframework.util.Assert;

import java.util.Objects;
import java.util.UUID;

public record ProfileId(String id) {

    public ProfileId {
        Assert.notNull(id, "ProfileId cannot be null");
    }

    public static ProfileId of(String value) {
        return new ProfileId(value);
    }

    public static ProfileId generate() {
        return new ProfileId(UUID.randomUUID().toString());
    }


    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        ProfileId profileId = (ProfileId) o;
        return Objects.equals(id, profileId.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
