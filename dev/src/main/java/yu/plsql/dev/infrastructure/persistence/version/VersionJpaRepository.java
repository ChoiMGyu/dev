package yu.plsql.dev.infrastructure.persistence.version;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface VersionJpaRepository extends JpaRepository<VersionJpaEntity, Long> {
    List<VersionJpaEntity> findBySourceObjectIdOrderByVersionNumberDesc(Long sourceObjectId);
    Optional<VersionJpaEntity> findTopBySourceObjectIdOrderByVersionNumberDesc(Long sourceObjectId);
    int countBySourceObjectId(Long sourceObjectId);
}
