package yu.plsql.dev.application.version;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import yu.plsql.dev.application.version.dto.CreateVersionCommand;
import yu.plsql.dev.common.exception.BusinessException;
import yu.plsql.dev.common.exception.ErrorCode;
import yu.plsql.dev.domain.source.entity.SourceObject;
import yu.plsql.dev.domain.source.repository.OracleMetaRepository;
import yu.plsql.dev.domain.source.repository.SourceObjectRepository;
import yu.plsql.dev.domain.version.entity.Version;
import yu.plsql.dev.domain.version.repository.VersionRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VersionService {

    private final VersionRepository versionRepository;
    private final SourceObjectRepository sourceObjectRepository;
    private final OracleMetaRepository oracleMetaRepository;

    @Transactional
    public Version createVersion(CreateVersionCommand cmd) {
        SourceObject source = sourceObjectRepository.findById(cmd.getSourceObjectId())
                .orElseThrow(() -> new BusinessException(ErrorCode.SOURCE_OBJECT_NOT_FOUND));

        // Oracle에서 현재 소스 스냅샷 수집
        String currentSource = oracleMetaRepository.fetchSourceContent(
                source.getSchemaName(), source.getObjectName(), source.getObjectType());

        int nextVersion = versionRepository.countBySourceObjectId(source.getId()) + 1;
        Version version = Version.create(source.getId(), nextVersion,
                currentSource, cmd.getCommitMessage(), cmd.getAuthorId());

        return versionRepository.save(version);
    }

    public List<Version> listVersions(Long sourceObjectId) {
        sourceObjectRepository.findById(sourceObjectId)
                .orElseThrow(() -> new BusinessException(ErrorCode.SOURCE_OBJECT_NOT_FOUND));
        return versionRepository.findBySourceObjectId(sourceObjectId);
    }

    public Version getVersion(Long versionId) {
        return versionRepository.findById(versionId)
                .orElseThrow(() -> new BusinessException(ErrorCode.VERSION_NOT_FOUND));
    }
}
