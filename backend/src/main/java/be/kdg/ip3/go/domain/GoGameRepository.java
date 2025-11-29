package be.kdg.ip3.go.domain;

import org.jmolecules.ddd.annotation.Repository;

import java.util.Optional;

@Repository
public interface GoGameRepository {
    
    void save(GoGame game);
    
    Optional<GoGame> findById(GameId gameId);
    
    boolean exists(GameId gameId);
}
