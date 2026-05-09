package yu.plsql.dev.domain.user.entity;

import lombok.Getter;
import yu.plsql.dev.domain.user.enums.UserRole;

import java.time.LocalDateTime;

@Getter
public class User {

    private Long id;
    private String username;
    private String password;
    private UserRole role;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static User create(String username, String encodedPassword, UserRole role) {
        User user = new User();
        user.username = username;
        user.password = encodedPassword;
        user.role = role;
        user.active = true;
        user.createdAt = LocalDateTime.now();
        return user;
    }

    public void changeRole(UserRole newRole) {
        this.role = newRole;
        this.updatedAt = LocalDateTime.now();
    }

    public void deactivate() {
        this.active = false;
        this.updatedAt = LocalDateTime.now();
    }

    // for reconstruction from persistence
    public static User reconstruct(Long id, String username, String password,
                                   UserRole role, boolean active,
                                   LocalDateTime createdAt, LocalDateTime updatedAt) {
        User user = new User();
        user.id = id;
        user.username = username;
        user.password = password;
        user.role = role;
        user.active = active;
        user.createdAt = createdAt;
        user.updatedAt = updatedAt;
        return user;
    }
}
