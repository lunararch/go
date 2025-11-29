package be.kdg.ip3.go.exceptions;

public class GameNotFoundException extends NotFoundException {
    public GameNotFoundException(String gameId) {
        super("Game not found with ID: " + gameId);
    }
}
