package yu.plsql.dev.application.user;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import yu.plsql.dev.application.user.dto.CreateUserCommand;
import yu.plsql.dev.common.exception.BusinessException;
import yu.plsql.dev.common.exception.ErrorCode;
import yu.plsql.dev.domain.user.entity.User;
import yu.plsql.dev.domain.user.enums.UserRole;
import yu.plsql.dev.domain.user.repository.UserRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public User createUser(CreateUserCommand cmd) {
        if (userRepository.existsByUsername(cmd.getUsername())) {
            throw new BusinessException(ErrorCode.USER_ALREADY_EXISTS);
        }
        String encoded = passwordEncoder.encode(cmd.getRawPassword());
        return userRepository.save(User.create(cmd.getUsername(), encoded, cmd.getRole()));
    }

    @Transactional(readOnly = true)
    public List<User> listUsers() {
        return userRepository.findAll();
    }

    @Transactional(readOnly = true)
    public User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
    }

    public void changeRole(Long targetUserId, UserRole newRole, String requesterUsername) {
        User target = userRepository.findById(targetUserId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        if (target.getUsername().equals("admin")) {
            throw new BusinessException(ErrorCode.CANNOT_MODIFY_ADMIN);
        }
        target.changeRole(newRole);
        userRepository.save(target);
    }

    public void deactivateUser(Long targetUserId) {
        User target = userRepository.findById(targetUserId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        if (target.getUsername().equals("admin")) {
            throw new BusinessException(ErrorCode.CANNOT_MODIFY_ADMIN);
        }
        target.deactivate();
        userRepository.save(target);
    }
}
