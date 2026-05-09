package yu.plsql.dev.infrastructure.persistence.source;

import org.springframework.data.jpa.repository.JpaRepository;
import yu.plsql.dev.domain.source.enums.ObjectType;

import java.util.Optional;

public interface SourceObjectJpaRepository extends JpaRepository<SourceObjectJpaEntity, Long> {
    Optional<SourceObjectJpaEntity> findByObjectNameAndObjectTypeAndSchemaName(
            String objectName, ObjectType objectType, String schemaName);
    boolean existsByObjectNameAndObjectTypeAndSchemaName(
            String objectName, ObjectType objectType, String schemaName);
}
