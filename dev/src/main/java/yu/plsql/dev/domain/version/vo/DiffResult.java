package yu.plsql.dev.domain.version.vo;

import lombok.Getter;
import yu.plsql.dev.domain.source.enums.ObjectType;

import java.util.List;

@Getter
public class DiffResult {

    private final Long fromVersionId;
    private final Long toVersionId;
    private final String objectName;
    private final ObjectType objectType;
    private final List<DiffLine> lines;
    private final int addedCount;
    private final int removedCount;
    private final int unchangedCount;

    private DiffResult(Long fromVersionId, Long toVersionId, String objectName,
                       ObjectType objectType, List<DiffLine> lines,
                       int addedCount, int removedCount, int unchangedCount) {
        this.fromVersionId = fromVersionId;
        this.toVersionId = toVersionId;
        this.objectName = objectName;
        this.objectType = objectType;
        this.lines = lines;
        this.addedCount = addedCount;
        this.removedCount = removedCount;
        this.unchangedCount = unchangedCount;
    }

    public static DiffResult of(Long fromVersionId, Long toVersionId,
                                String objectName, ObjectType objectType,
                                List<DiffLine> lines) {
        int added     = (int) lines.stream().filter(l -> l.getType() == DiffType.ADDED).count();
        int removed   = (int) lines.stream().filter(l -> l.getType() == DiffType.REMOVED).count();
        int unchanged = (int) lines.stream().filter(l -> l.getType() == DiffType.UNCHANGED).count();
        return new DiffResult(fromVersionId, toVersionId, objectName, objectType,
                lines, added, removed, unchanged);
    }
}
