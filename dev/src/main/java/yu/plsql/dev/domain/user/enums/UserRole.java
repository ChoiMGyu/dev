package yu.plsql.dev.domain.user.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum UserRole {
    READONLY(1, "읽기 전용"),
    DEVELOPER(2, "개발자"),
    ADMIN(3, "관리자");

    private final int level;
    private final String displayName;

    public boolean isAtLeast(UserRole required) {
        return this.level >= required.level;
    }
}
