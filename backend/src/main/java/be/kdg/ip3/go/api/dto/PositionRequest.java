package be.kdg.ip3.go.api.dto;

import jakarta.validation.constraints.Min;

public record PositionRequest(
    @Min(0) int row,
    @Min(0) int col
) {}
