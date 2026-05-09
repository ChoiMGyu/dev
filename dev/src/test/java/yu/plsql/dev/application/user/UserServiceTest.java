package yu.plsql.dev.application.user;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import yu.plsql.dev.application.user.dto.CreateUserCommand;
import yu.plsql.dev.common.exception.BusinessException;
import yu.plsql.dev.common.exception.ErrorCode;
import yu.plsql.dev.domain.user.entity.User;
import yu.plsql.dev.domain.user.enums.UserRole;
import yu.plsql.dev.domain.user.repository.UserRepository;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Transactional
class UserServiceTest {

    @Autowired UserService userService;
    @Autowired UserRepository userRepository;

    @Test
    @DisplayName("사용자 생성 - 정상")
    void createUser_success() {
        CreateUserCommand cmd = new CreateUserCommand("testuser", "password123", UserRole.DEVELOPER);
        User created = userService.createUser(cmd);

        assertThat(created.getId()).isNotNull();
        assertThat(created.getUsername()).isEqualTo("testuser");
        assertThat(created.getRole()).isEqualTo(UserRole.DEVELOPER);
        assertThat(created.isActive()).isTrue();
    }

    @Test
    @DisplayName("사용자 생성 - 비밀번호 BCrypt 인코딩 검증")
    void createUser_passwordEncoded() {
        CreateUserCommand cmd = new CreateUserCommand("pwtest", "plainPassword", UserRole.READONLY);
        User created = userService.createUser(cmd);

        // 평문 비밀번호가 그대로 저장되면 안 됨
        assertThat(created.getPassword()).isNotEqualTo("plainPassword");
        assertThat(created.getPassword()).startsWith("$2a$");
    }

    @Test
    @DisplayName("사용자 생성 - 중복 사용자명 예외")
    void createUser_duplicateUsername_throwsException() {
        userService.createUser(new CreateUserCommand("dupuser", "pass123!", UserRole.READONLY));

        assertThatThrownBy(() ->
                userService.createUser(new CreateUserCommand("dupuser", "pass456!", UserRole.DEVELOPER))
        )
        .isInstanceOf(BusinessException.class)
        .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                .isEqualTo(ErrorCode.USER_ALREADY_EXISTS));
    }

    @Test
    @DisplayName("권한 변경 - 정상")
    void changeRole_success() {
        User user = userService.createUser(new CreateUserCommand("roletest", "pass123!", UserRole.READONLY));
        userService.changeRole(user.getId(), UserRole.DEVELOPER, "admin");

        User updated = userService.getUser(user.getId());
        assertThat(updated.getRole()).isEqualTo(UserRole.DEVELOPER);
    }

    @Test
    @DisplayName("권한 변경 - admin 계정 변경 불가")
    void changeRole_adminProtected() {
        User admin = userRepository.findByUsername("admin").orElseThrow();

        assertThatThrownBy(() -> userService.changeRole(admin.getId(), UserRole.READONLY, "admin"))
                .isInstanceOf(BusinessException.class)
                .satisfies(ex -> assertThat(((BusinessException) ex).getErrorCode())
                        .isEqualTo(ErrorCode.CANNOT_MODIFY_ADMIN));
    }

    @Test
    @DisplayName("사용자 목록 조회 - 관리자 포함 전체 반환")
    void listUsers_containsAdmin() {
        List<User> users = userService.listUsers();
        assertThat(users).extracting(User::getUsername)
                .contains("admin");
    }
}
