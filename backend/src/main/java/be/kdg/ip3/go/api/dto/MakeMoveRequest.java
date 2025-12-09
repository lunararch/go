package be.kdg.ip3.go.api.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record MakeMoveRequest(
        @NotNull(message = "Row is required")
        @Min(value = 0, message = "Row must be >= 0")
        @Max(value = 18, message = "Row must be < 19")
        Integer row,
        
        @NotNull(message = "Column is required")
        @Min(value = 0, message = "Column must be >= 0")
        @Max(value = 18, message = "Column must be < 19")
        Integer col


) {}
