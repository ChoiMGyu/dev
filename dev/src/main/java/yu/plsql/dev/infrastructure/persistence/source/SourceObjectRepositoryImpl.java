package yu.plsql.dev.infrastructure.persistence.source;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import yu.plsql.dev.domain.source.entity.SourceObject;
import yu.plsql.dev.domain.source.enums.ObjectType;
import yu.plsql.dev.domain.source.repository.SourceObjectRepository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class SourceObjectRepositoryImpl implements SourceObjectRepository {

    private final SourceObjectJpaRepository jpaRepository;

    @Override
    public SourceObject save(SourceObject sourceObject) {
        return jpaRepository.save(SourceObjectJpaEntity.from(sourceObject)).toDomain();
    }

    @Override
    public Optional<SourceObject> findById(Long id) {
        return jpaRepository.findById(id).map(SourceObjectJpaEntity::toDomain);
    }

    @Override
    public Optional<SourceObject> findByObjectNameAndTypeAndSchema(
            String name, ObjectType type, String schema) {
        return jpaRepository.findByObjectNameAndObjectTypeAndSchemaName(name, type, schema)
                .map(SourceObjectJpaEntity::toDomain);
    }

    @Override
    public List<SourceObject> findAllRegistered() {
        return jpaRepository.findAll().stream()
                .map(SourceObjectJpaEntity::toDomain)
                .toList();
    }

    @Override
    public boolean existsByObjectNameAndTypeAndSchema(String name, ObjectType type, String schema) {
        return jpaRepository.existsByObjectNameAndObjectTypeAndSchemaName(name, type, schema);
    }
}
