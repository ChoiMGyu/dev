package yu.plsql.dev.application.user.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import yu.plsql.dev.domain.user.enums.UserRole;

@Getter
@AllArgsConstructor
public class CreateUserCommand {
    private final String username;
    private final String rawPassword;
    private final UserRole role;
}
