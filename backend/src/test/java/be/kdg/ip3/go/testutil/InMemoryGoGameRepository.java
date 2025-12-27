package be.kdg.ip3.go.testutil;

import be.kdg.ip3.go.domain.GameId;
import be.kdg.ip3.go.domain.GoGame;
import be.kdg.ip3.go.domain.GoGameRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryGoGameRepository implements GoGameRepository {

    private final Map<GameId, GoGame> games = new HashMap<>();

    @Override
    public void save(GoGame game) {
        games.put(game.getGameId(), game);
    }

    @Override
    public Optional<GoGame> findById(GameId gameId) {
        return Optional.ofNullable(games.get(gameId));
    }

    @Override
    public boolean exists(GameId gameId) {
        return games.containsKey(gameId);
    }

    public void clear() {
        games.clear();
    }

    public int count() {
        return games.size();
    }

    public boolean isEmpty() {
        return games.isEmpty();
    }

    public Map<GameId, GoGame> getAll() {
        return new HashMap<>(games);
    }
}
