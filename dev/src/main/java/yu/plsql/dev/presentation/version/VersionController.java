package yu.plsql.dev.presentation.version;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import yu.plsql.dev.application.source.SourceService;
import yu.plsql.dev.application.version.VersionService;
import yu.plsql.dev.application.version.dto.CreateVersionCommand;
import yu.plsql.dev.domain.source.entity.SourceObject;
import yu.plsql.dev.domain.version.entity.Version;
import yu.plsql.dev.infrastructure.security.SessionUser;

import java.util.List;

@Controller
@RequestMapping("/versions")
@RequiredArgsConstructor
public class VersionController {

    private final VersionService versionService;
    private final SourceService sourceService;

    // 버전 이력 목록
    @GetMapping("/source/{sourceId}")
    public String listBySource(@PathVariable Long sourceId, Model model) {
        SourceObject source = sourceService.getById(sourceId);
        List<Version> versions = versionService.listVersions(sourceId);
        model.addAttribute("source", source);
        model.addAttribute("versions", versions);
        return "version/list";
    }

    // 버전 상세
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Version version = versionService.getVersion(id);
        SourceObject source = sourceService.getById(version.getSourceObjectId());
        model.addAttribute("version", version);
        model.addAttribute("source", source);
        return "version/detail";
    }

    // 버전 생성 폼
    @GetMapping("/new")
    public String createForm(@RequestParam Long sourceId, Model model) {
        SourceObject source = sourceService.getById(sourceId);
        String currentSource = sourceService.getCurrentSource(
                source.getSchemaName(), source.getObjectName(), source.getObjectType());
        model.addAttribute("source", source);
        model.addAttribute("currentSource", currentSource);
        return "version/create";
    }

    // 버전 생성 처리
    @PostMapping
    public String create(@RequestParam Long sourceObjectId,
                         @RequestParam String commitMessage,
                         @AuthenticationPrincipal SessionUser currentUser,
                         RedirectAttributes redirectAttributes) {
        Version created = versionService.createVersion(
                new CreateVersionCommand(sourceObjectId, commitMessage, currentUser.getId()));
        redirectAttributes.addFlashAttribute("successMessage",
                "v" + created.getVersionNumber() + " 버전이 생성되었습니다.");
        return "redirect:/versions/source/" + sourceObjectId;
    }
}
