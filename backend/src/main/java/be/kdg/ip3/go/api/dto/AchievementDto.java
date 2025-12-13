package be.kdg.ip3.go.api.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AchievementDto(
        @JsonProperty("code")
        String code,
        @JsonProperty("name")
        String name,
        @JsonProperty("description")
        String description
) {
}
