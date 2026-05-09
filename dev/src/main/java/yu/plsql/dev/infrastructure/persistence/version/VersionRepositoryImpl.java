package yu.plsql.dev.infrastructure.persistence.version;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import yu.plsql.dev.domain.version.entity.Version;
import yu.plsql.dev.domain.version.repository.VersionRepository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class VersionRepositoryImpl implements VersionRepository {

    private final VersionJpaRepository jpaRepository;

    @Override
    public Version save(Version version) {
        return jpaRepository.save(VersionJpaEntity.from(version)).toDomain();
    }

    @Override
    public Optional<Version> findById(Long id) {
        return jpaRepository.findById(id).map(VersionJpaEntity::toDomain);
    }

    @Override
    public List<Version> findBySourceObjectId(Long sourceObjectId) {
        return jpaRepository.findBySourceObjectIdOrderByVersionNumberDesc(sourceObjectId).stream()
                .map(VersionJpaEntity::toDomain)
                .toList();
    }

    @Override
    public Optional<Version> findLatestBySourceObjectId(Long sourceObjectId) {
        return jpaRepository.findTopBySourceObjectIdOrderByVersionNumberDesc(sourceObjectId)
                .map(VersionJpaEntity::toDomain);
    }

    @Override
    public int countBySourceObjectId(Long sourceObjectId) {
        return jpaRepository.countBySourceObjectId(sourceObjectId);
    }
}
