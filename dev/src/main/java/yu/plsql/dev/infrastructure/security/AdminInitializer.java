package yu.plsql.dev.infrastructure.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import yu.plsql.dev.domain.user.entity.User;
import yu.plsql.dev.domain.user.enums.UserRole;
import yu.plsql.dev.domain.user.repository.UserRepository;

@Slf4j
@Component
@Order(1)
@RequiredArgsConstructor
public class AdminInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.username:admin}")
    private String adminUsername;

    @Value("${app.admin.default-password}")
    private String adminDefaultPassword;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.existsByUsername(adminUsername)) {
            log.info("관리자 계정이 이미 존재합니다. username={}", adminUsername);
            return;
        }
        String encoded = passwordEncoder.encode(adminDefaultPassword);
        User admin = User.create(adminUsername, encoded, UserRole.ADMIN);
        userRepository.save(admin);
        log.info("기본 관리자 계정이 생성되었습니다. username={}", adminUsername);
    }
}
