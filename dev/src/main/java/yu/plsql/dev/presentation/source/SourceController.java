package yu.plsql.dev.presentation.source;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import yu.plsql.dev.application.source.SourceService;
import yu.plsql.dev.application.source.dto.RegisterSourceCommand;
import yu.plsql.dev.domain.source.enums.ObjectType;
import yu.plsql.dev.infrastructure.security.SessionUser;

@Controller
@RequestMapping("/sources")
@RequiredArgsConstructor
public class SourceController {

    private final SourceService sourceService;

    // Oracle 메타 객체 목록
    @GetMapping("/oracle")
    public String oracleObjects(@RequestParam(required = false) String schema,
                                @RequestParam(required = false) ObjectType type,
                                Model model) {
        String resolvedSchema = (schema == null || schema.isBlank()) ? "HR" : schema;
        model.addAttribute("objects", sourceService.searchOracleObjects(resolvedSchema, type));
        model.addAttribute("registeredSources", sourceService.listRegistered());
        model.addAttribute("objectTypes", ObjectType.values());
        model.addAttribute("schema", resolvedSchema);
        model.addAttribute("selectedType", type);
        return "source/oracle";
    }

    // 선택 객체 소스 미리보기 (Ajax용 fragment)
    @GetMapping("/oracle/preview")
    public String previewSource(@RequestParam String schema,
                                @RequestParam String name,
                                @RequestParam ObjectType type,
                                Model model) {
        model.addAttribute("sourceContent", sourceService.getCurrentSource(schema, name, type));
        model.addAttribute("objectName", name);
        model.addAttribute("objectType", type);
        return "source/preview :: content";
    }

    // 형상관리 등록 객체 목록
    @GetMapping
    public String registeredList(Model model) {
        model.addAttribute("sources", sourceService.listRegistered());
        return "source/registered";
    }

    // 형상관리 등록
    @PostMapping("/register")
    public String register(@RequestParam String objectName,
                           @RequestParam ObjectType objectType,
                           @RequestParam String schemaName,
                           @AuthenticationPrincipal SessionUser currentUser,
                           RedirectAttributes redirectAttributes) {
        sourceService.register(new RegisterSourceCommand(objectName, objectType, schemaName, currentUser.getId()));
        redirectAttributes.addFlashAttribute("successMessage",
                objectName + " (" + objectType + ") 형상관리에 등록되었습니다.");
        return "redirect:/sources";
    }
}
