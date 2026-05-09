package yu.plsql.dev.presentation.dashboard;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import yu.plsql.dev.application.source.SourceService;
import yu.plsql.dev.application.user.UserService;
import yu.plsql.dev.application.version.VersionService;
import yu.plsql.dev.domain.source.entity.SourceObject;
import yu.plsql.dev.domain.version.entity.Version;
import yu.plsql.dev.domain.version.repository.VersionRepository;
import yu.plsql.dev.infrastructure.security.SessionUser;

import java.util.ArrayList;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final UserService userService;
    private final SourceService sourceService;
    private final VersionRepository versionRepository;

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal SessionUser user, Model model) {
        List<SourceObject> sources = sourceService.listRegistered();
        int totalVersions = sources.stream()
                .mapToInt(s -> versionRepository.countBySourceObjectId(s.getId()))
                .sum();

        // 최근 버전 5개 수집
        List<Version> recentVersions = new ArrayList<>();
        for (SourceObject src : sources) {
            recentVersions.addAll(versionRepository.findBySourceObjectId(src.getId()));
        }
        recentVersions.sort((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()));
        List<Version> top5 = recentVersions.stream().limit(5).toList();

        model.addAttribute("totalSources", sources.size());
        model.addAttribute("totalVersions", totalVersions);
        model.addAttribute("totalUsers", userService.listUsers().size());
        model.addAttribute("recentVersions", top5);
        model.addAttribute("sources", sources);
        return "dashboard";
    }
}
