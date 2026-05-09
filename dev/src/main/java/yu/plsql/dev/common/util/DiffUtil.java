package yu.plsql.dev.common.util;

import com.github.difflib.DiffUtils;
import com.github.difflib.patch.AbstractDelta;
import com.github.difflib.patch.Patch;
import yu.plsql.dev.domain.source.enums.ObjectType;
import yu.plsql.dev.domain.version.vo.DiffLine;
import yu.plsql.dev.domain.version.vo.DiffResult;
import yu.plsql.dev.domain.version.vo.DiffType;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class DiffUtil {

    private DiffUtil() {}

    public static DiffResult compute(Long fromVersionId, Long toVersionId,
                                     String fromContent, String toContent,
                                     String objectName, ObjectType objectType) {

        List<String> original = splitLines(fromContent);
        List<String> revised  = splitLines(toContent);
        Patch<String> patch   = DiffUtils.diff(original, revised);

        List<DiffLine> lines  = buildDiffLines(original, patch);
        return DiffResult.of(fromVersionId, toVersionId, objectName, objectType, lines);
    }

    private static List<DiffLine> buildDiffLines(List<String> original, Patch<String> patch) {
        List<DiffLine> result = new ArrayList<>();
        int originalPos = 0;

        for (AbstractDelta<String> delta : patch.getDeltas()) {
            int deltaStart = delta.getSource().getPosition();

            // unchanged lines before this delta
            for (int i = originalPos; i < deltaStart; i++) {
                result.add(new DiffLine(i + 1, DiffType.UNCHANGED, original.get(i)));
            }

            switch (delta.getType()) {
                case INSERT -> delta.getTarget().getLines().forEach(
                        line -> result.add(new DiffLine(0, DiffType.ADDED, line)));
                case DELETE -> {
                    List<String> srcLines = delta.getSource().getLines();
                    for (int i = 0; i < srcLines.size(); i++) {
                        result.add(new DiffLine(deltaStart + i + 1, DiffType.REMOVED, srcLines.get(i)));
                    }
                }
                case CHANGE -> {
                    List<String> srcLines = delta.getSource().getLines();
                    for (int i = 0; i < srcLines.size(); i++) {
                        result.add(new DiffLine(deltaStart + i + 1, DiffType.REMOVED, srcLines.get(i)));
                    }
                    delta.getTarget().getLines().forEach(
                            line -> result.add(new DiffLine(0, DiffType.ADDED, line)));
                }
            }

            originalPos = deltaStart + delta.getSource().getLines().size();
        }

        // remaining unchanged lines
        for (int i = originalPos; i < original.size(); i++) {
            result.add(new DiffLine(i + 1, DiffType.UNCHANGED, original.get(i)));
        }

        return result;
    }

    private static List<String> splitLines(String content) {
        if (content == null || content.isBlank()) return List.of();
        return Arrays.asList(content.split("\n", -1));
    }
}
