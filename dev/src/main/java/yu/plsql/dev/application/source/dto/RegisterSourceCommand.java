package yu.plsql.dev.application.source.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import yu.plsql.dev.domain.source.enums.ObjectType;

@Getter
@AllArgsConstructor
public class RegisterSourceCommand {
    private final String objectName;
    private final ObjectType objectType;
    private final String schemaName;
    private final Long userId;
}
