package yu.plsql.dev.presentation.common;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import yu.plsql.dev.infrastructure.security.SessionUser;

@ControllerAdvice
public class GlobalModelAttributes {

    @ModelAttribute("currentUser")
    public SessionUser currentUser(@AuthenticationPrincipal SessionUser user) {
        return user;
    }
}
