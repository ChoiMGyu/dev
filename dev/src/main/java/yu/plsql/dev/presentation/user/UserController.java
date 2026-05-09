package yu.plsql.dev.presentation.user;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import yu.plsql.dev.application.user.UserService;
import yu.plsql.dev.application.user.dto.CreateUserCommand;
import yu.plsql.dev.domain.user.enums.UserRole;
import yu.plsql.dev.infrastructure.security.SessionUser;

@Controller
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("users", userService.listUsers());
        model.addAttribute("roles", UserRole.values());
        return "user/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("roles", UserRole.values());
        return "user/create";
    }

    @PostMapping
    public String create(@RequestParam String username,
                         @RequestParam String password,
                         @RequestParam UserRole role,
                         RedirectAttributes redirectAttributes) {
        userService.createUser(new CreateUserCommand(username, password, role));
        redirectAttributes.addFlashAttribute("successMessage",
                "사용자 '" + username + "'이(가) 생성되었습니다.");
        return "redirect:/users";
    }

    @PostMapping("/{id}/role")
    public String changeRole(@PathVariable Long id,
                             @RequestParam UserRole role,
                             @AuthenticationPrincipal SessionUser currentUser,
                             RedirectAttributes redirectAttributes) {
        userService.changeRole(id, role, currentUser.getUsername());
        redirectAttributes.addFlashAttribute("successMessage", "권한이 변경되었습니다.");
        return "redirect:/users";
    }

    @PostMapping("/{id}/deactivate")
    public String deactivate(@PathVariable Long id,
                             RedirectAttributes redirectAttributes) {
        userService.deactivateUser(id);
        redirectAttributes.addFlashAttribute("successMessage", "계정이 비활성화되었습니다.");
        return "redirect:/users";
    }
}
