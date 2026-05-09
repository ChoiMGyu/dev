package yu.plsql.dev.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // User
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "사용자를 찾을 수 없습니다."),
    USER_ALREADY_EXISTS(HttpStatus.CONFLICT, "이미 존재하는 사용자명입니다."),
    CANNOT_MODIFY_ADMIN(HttpStatus.FORBIDDEN, "관리자 계정은 수정할 수 없습니다."),

    // Source
    SOURCE_OBJECT_NOT_FOUND(HttpStatus.NOT_FOUND, "형상관리 객체를 찾을 수 없습니다."),
    SOURCE_ALREADY_REGISTERED(HttpStatus.CONFLICT, "이미 형상관리에 등록된 객체입니다."),
    UNSUPPORTED_OBJECT_TYPE(HttpStatus.BAD_REQUEST, "지원하지 않는 Oracle 객체 유형입니다."),

    // Version
    VERSION_NOT_FOUND(HttpStatus.NOT_FOUND, "버전을 찾을 수 없습니다."),
    SAME_VERSION_DIFF(HttpStatus.BAD_REQUEST, "동일한 버전은 비교할 수 없습니다."),
    DIFFERENT_SOURCE_DIFF(HttpStatus.BAD_REQUEST, "다른 객체의 버전은 비교할 수 없습니다."),

    // Auth
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "로그인이 필요합니다."),
    FORBIDDEN(HttpStatus.FORBIDDEN, "접근 권한이 없습니다."),

    // System
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "시스템 오류가 발생했습니다.");

    private final HttpStatus status;
    private final String message;
}
