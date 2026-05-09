package yu.plsql.dev.domain.source.repository;

import yu.plsql.dev.domain.source.entity.SourceObject;
import yu.plsql.dev.domain.source.enums.ObjectType;

import java.util.List;
import java.util.Optional;

public interface SourceObjectRepository {
    SourceObject save(SourceObject sourceObject);
    Optional<SourceObject> findById(Long id);
    Optional<SourceObject> findByObjectNameAndTypeAndSchema(String name, ObjectType type, String schema);
    List<SourceObject> findAllRegistered();
    boolean existsByObjectNameAndTypeAndSchema(String name, ObjectType type, String schema);
}
