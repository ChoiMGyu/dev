package yu.plsql.dev.application.version.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CreateVersionCommand {
    private final Long sourceObjectId;
    private final String commitMessage;
    private final Long authorId;
}
