package yu.plsql.dev.infrastructure.security;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import yu.plsql.dev.domain.user.entity.User;
import yu.plsql.dev.domain.user.enums.UserRole;
import yu.plsql.dev.domain.user.repository.UserRepository;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
class AdminInitializerTest {

    @Autowired UserRepository userRepository;
    @Autowired PasswordEncoder passwordEncoder;

    @Value("${app.admin.username:admin}")
    String adminUsername;

    @Value("${app.admin.default-password}")
    String adminPassword;

    @Test
    @DisplayName("앱 시작 시 admin 계정이 자동 생성된다")
    void adminCreatedOnStartup() {
        User admin = userRepository.findByUsername(adminUsername)
                .orElseThrow(() -> new AssertionError("admin 계정이 존재하지 않습니다"));

        assertThat(admin.getUsername()).isEqualTo(adminUsername);
        assertThat(admin.getRole()).isEqualTo(UserRole.ADMIN);
        assertThat(admin.isActive()).isTrue();
    }

    @Test
    @DisplayName("admin 비밀번호가 BCrypt로 인코딩되어 있다")
    void adminPasswordEncoded() {
        User admin = userRepository.findByUsername(adminUsername).orElseThrow();

        assertThat(admin.getPassword()).startsWith("$2a$");
        assertThat(passwordEncoder.matches(adminPassword, admin.getPassword())).isTrue();
    }

    @Test
    @DisplayName("admin 계정은 중복 생성되지 않는다")
    void adminNotDuplicated() {
        long adminCount = userRepository.findAll().stream()
                .filter(u -> u.getUsername().equals(adminUsername))
                .count();
        assertThat(adminCount).isEqualTo(1);
    }
}
