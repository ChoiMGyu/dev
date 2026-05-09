package yu.plsql.dev.domain.source.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import yu.plsql.dev.domain.source.enums.ObjectType;

@Getter
@AllArgsConstructor
public class OracleObjectInfo {
    private final String objectName;
    private final ObjectType objectType;
    private final String schemaName;
}
