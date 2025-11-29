package be.kdg.ip3.go.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GoGameJpaRepository extends JpaRepository<GoGameJpaEntity, String> {
}
