package yu.plsql.dev.domain.version.vo;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class DiffLine {
    private final int lineNumber;
    private final DiffType type;
    private final String content;
}
