package be.kdg.ip3.go.infrastructure;

import be.kdg.ip3.go.domain.GameId;
import be.kdg.ip3.go.domain.GoGame;
import be.kdg.ip3.go.domain.GoGameRepository;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class GoGameRepositoryImpl implements GoGameRepository {

    private final GoGameJpaRepository jpaRepository;

    public GoGameRepositoryImpl(GoGameJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void save(GoGame game) {
        JpaGoGameEntity entity = JpaGoGameEntity.fromDomain(game);
        jpaRepository.save(entity);
    }

    @Override
    public Optional<GoGame> findById(GameId gameId) {
        return jpaRepository.findById(gameId.id())
                .map(JpaGoGameEntity::toDomain);
    }

    @Override
    public boolean exists(GameId gameId) {
        return jpaRepository.existsById(gameId.id());
    }
}
