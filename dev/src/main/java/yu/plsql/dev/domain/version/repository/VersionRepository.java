package yu.plsql.dev.domain.version.repository;

import yu.plsql.dev.domain.version.entity.Version;

import java.util.List;
import java.util.Optional;

public interface VersionRepository {
    Version save(Version version);
    Optional<Version> findById(Long id);
    List<Version> findBySourceObjectId(Long sourceObjectId);
    Optional<Version> findLatestBySourceObjectId(Long sourceObjectId);
    int countBySourceObjectId(Long sourceObjectId);
}
