package be.kdg.ip3.go.api.dto;

public record RegisterGameResponse(
        boolean success,
        String message,
        String data
) {
    public static RegisterGameResponse success(String registrationId) {
        return new RegisterGameResponse(
                true,
                "Game registered to platform successfully",
                registrationId
        );
    }

    public static RegisterGameResponse error(String message) {
        return new RegisterGameResponse(
                false,
                message,
                null
        );
    }
}
