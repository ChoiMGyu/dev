package yu.plsql.dev.application.diff;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import yu.plsql.dev.common.exception.BusinessException;
import yu.plsql.dev.common.exception.ErrorCode;
import yu.plsql.dev.common.util.DiffUtil;
import yu.plsql.dev.domain.source.entity.SourceObject;
import yu.plsql.dev.domain.source.repository.SourceObjectRepository;
import yu.plsql.dev.domain.version.entity.Version;
import yu.plsql.dev.domain.version.repository.VersionRepository;
import yu.plsql.dev.domain.version.vo.DiffResult;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DiffService {

    private final VersionRepository versionRepository;
    private final SourceObjectRepository sourceObjectRepository;

    public DiffResult diff(Long fromVersionId, Long toVersionId) {
        if (fromVersionId.equals(toVersionId)) {
            throw new BusinessException(ErrorCode.SAME_VERSION_DIFF);
        }

        Version from = versionRepository.findById(fromVersionId)
                .orElseThrow(() -> new BusinessException(ErrorCode.VERSION_NOT_FOUND));
        Version to = versionRepository.findById(toVersionId)
                .orElseThrow(() -> new BusinessException(ErrorCode.VERSION_NOT_FOUND));

        if (!from.getSourceObjectId().equals(to.getSourceObjectId())) {
            throw new BusinessException(ErrorCode.DIFFERENT_SOURCE_DIFF);
        }

        SourceObject source = sourceObjectRepository.findById(from.getSourceObjectId())
                .orElseThrow(() -> new BusinessException(ErrorCode.SOURCE_OBJECT_NOT_FOUND));

        return DiffUtil.compute(
                fromVersionId, toVersionId,
                from.getSourceContent(), to.getSourceContent(),
                source.getObjectName(), source.getObjectType()
        );
    }
}
