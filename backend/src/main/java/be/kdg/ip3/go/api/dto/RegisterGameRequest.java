package be.kdg.ip3.go.api.dto;

import jakarta.validation.constraints.NotBlank;

public record RegisterGameRequest(
        @NotBlank(message = "Frontend URL is required")
        String frontendUrl
) {
}
