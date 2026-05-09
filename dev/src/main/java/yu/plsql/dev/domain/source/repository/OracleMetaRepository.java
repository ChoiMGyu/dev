package yu.plsql.dev.domain.source.repository;

import yu.plsql.dev.domain.source.enums.ObjectType;
import yu.plsql.dev.domain.source.model.OracleObjectInfo;

import java.util.List;

public interface OracleMetaRepository {
    List<OracleObjectInfo> findAllObjects(String schemaName);
    List<OracleObjectInfo> findByType(String schemaName, ObjectType type);
    String fetchSourceContent(String schema, String name, ObjectType type);
}
