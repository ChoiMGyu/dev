package yu.plsql.dev.application.export;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import yu.plsql.dev.common.exception.BusinessException;
import yu.plsql.dev.common.exception.ErrorCode;
import yu.plsql.dev.domain.source.entity.SourceObject;
import yu.plsql.dev.domain.source.repository.SourceObjectRepository;
import yu.plsql.dev.domain.version.entity.Version;
import yu.plsql.dev.domain.version.repository.VersionRepository;

import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExportService {

    private final VersionRepository versionRepository;
    private final SourceObjectRepository sourceObjectRepository;

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public byte[] exportAsSql(Long versionId) {
        Version version = versionRepository.findById(versionId)
                .orElseThrow(() -> new BusinessException(ErrorCode.VERSION_NOT_FOUND));

        SourceObject source = sourceObjectRepository.findById(version.getSourceObjectId())
                .orElseThrow(() -> new BusinessException(ErrorCode.SOURCE_OBJECT_NOT_FOUND));

        String sql = buildSql(version, source);
        return sql.getBytes(StandardCharsets.UTF_8);
    }

    public String getExportFileName(Long versionId) {
        Version version = versionRepository.findById(versionId)
                .orElseThrow(() -> new BusinessException(ErrorCode.VERSION_NOT_FOUND));
        SourceObject source = sourceObjectRepository.findById(version.getSourceObjectId())
                .orElseThrow(() -> new BusinessException(ErrorCode.SOURCE_OBJECT_NOT_FOUND));
        return source.getObjectName() + "_v" + version.getVersionNumber() + ".sql";
    }

    private String buildSql(Version version, SourceObject source) {
        return """
                -- ============================================================
                -- Object  : %s (%s)
                -- Schema  : %s
                -- Version : v%d
                -- Commit  : %s
                -- Exported: %s
                -- ============================================================

                CREATE OR REPLACE %s %s.%s
                %s
                /
                """.formatted(
                source.getObjectName(),
                source.getObjectType(),
                source.getSchemaName(),
                version.getVersionNumber(),
                version.getCommitMessage() != null ? version.getCommitMessage() : "",
                version.getCreatedAt().format(FMT),
                source.getObjectType().getCreateOrReplace(),
                source.getSchemaName(),
                source.getObjectName(),
                version.getSourceContent()
        );
    }
}
