package yu.plsql.dev.domain.source.enums;

import yu.plsql.dev.common.exception.BusinessException;
import yu.plsql.dev.common.exception.ErrorCode;

public enum ObjectType {
    PROCEDURE, FUNCTION, PACKAGE, PACKAGE_BODY, TRIGGER, VIEW;

    public static ObjectType fromOracleType(String oracleType) {
        return switch (oracleType.trim().toUpperCase()) {
            case "PROCEDURE"    -> PROCEDURE;
            case "FUNCTION"     -> FUNCTION;
            case "PACKAGE"      -> PACKAGE;
            case "PACKAGE BODY" -> PACKAGE_BODY;
            case "TRIGGER"      -> TRIGGER;
            case "VIEW"         -> VIEW;
            default -> throw new BusinessException(ErrorCode.UNSUPPORTED_OBJECT_TYPE,
                    "지원하지 않는 유형: " + oracleType);
        };
    }

    public String toOracleType() {
        return this == PACKAGE_BODY ? "PACKAGE BODY" : this.name();
    }

    public String getCreateOrReplace() {
        return switch (this) {
            case PACKAGE_BODY -> "PACKAGE BODY";
            default -> this.name();
        };
    }
}
