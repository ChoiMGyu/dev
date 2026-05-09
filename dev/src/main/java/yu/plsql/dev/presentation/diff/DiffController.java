package yu.plsql.dev.presentation.diff;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import yu.plsql.dev.application.diff.DiffService;
import yu.plsql.dev.application.source.SourceService;
import yu.plsql.dev.application.version.VersionService;
import yu.plsql.dev.domain.source.entity.SourceObject;
import yu.plsql.dev.domain.version.entity.Version;
import yu.plsql.dev.domain.version.vo.DiffResult;

import java.util.List;

@Controller
@RequestMapping("/diff")
@RequiredArgsConstructor
public class DiffController {

    private final DiffService diffService;
    private final VersionService versionService;
    private final SourceService sourceService;

    @GetMapping
    public String diffView(@RequestParam(required = false) Long from,
                           @RequestParam(required = false) Long to,
                           @RequestParam(required = false) Long sourceId,
                           Model model) {

        // 항상 등록된 소스 목록 제공 (드롭다운 선택용)
        model.addAttribute("sources", sourceService.listRegistered());

        if (sourceId != null) {
            SourceObject source = sourceService.getById(sourceId);
            List<Version> versions = versionService.listVersions(sourceId);
            model.addAttribute("source", source);
            model.addAttribute("versions", versions);

            if (from != null && to != null) {
                DiffResult result = diffService.diff(from, to);
                Version fromVersion = versionService.getVersion(from);
                Version toVersion   = versionService.getVersion(to);
                model.addAttribute("diffResult", result);
                model.addAttribute("fromVersion", fromVersion);
                model.addAttribute("toVersion", toVersion);
                model.addAttribute("selectedFrom", from);
                model.addAttribute("selectedTo", to);
            }
        }

        return "diff/view";
    }
}
