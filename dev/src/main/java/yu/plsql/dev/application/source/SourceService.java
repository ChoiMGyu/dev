package yu.plsql.dev.application.source;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import yu.plsql.dev.application.source.dto.RegisterSourceCommand;
import yu.plsql.dev.common.exception.BusinessException;
import yu.plsql.dev.common.exception.ErrorCode;
import yu.plsql.dev.domain.source.entity.SourceObject;
import yu.plsql.dev.domain.source.enums.ObjectType;
import yu.plsql.dev.domain.source.model.OracleObjectInfo;
import yu.plsql.dev.domain.source.repository.OracleMetaRepository;
import yu.plsql.dev.domain.source.repository.SourceObjectRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SourceService {

    private final SourceObjectRepository sourceObjectRepository;
    private final OracleMetaRepository oracleMetaRepository;

    public List<OracleObjectInfo> searchOracleObjects(String schema, ObjectType type) {
        if (type != null) {
            return oracleMetaRepository.findByType(schema, type);
        }
        return oracleMetaRepository.findAllObjects(schema);
    }

    public String getCurrentSource(String schema, String name, ObjectType type) {
        return oracleMetaRepository.fetchSourceContent(schema, name, type);
    }

    @Transactional
    public SourceObject register(RegisterSourceCommand cmd) {
        if (sourceObjectRepository.existsByObjectNameAndTypeAndSchema(
                cmd.getObjectName().toUpperCase(),
                cmd.getObjectType(),
                cmd.getSchemaName().toUpperCase())) {
            throw new BusinessException(ErrorCode.SOURCE_ALREADY_REGISTERED);
        }
        SourceObject obj = SourceObject.register(
                cmd.getObjectName(), cmd.getObjectType(), cmd.getSchemaName(), cmd.getUserId());
        return sourceObjectRepository.save(obj);
    }

    public List<SourceObject> listRegistered() {
        return sourceObjectRepository.findAllRegistered();
    }

    public SourceObject getById(Long id) {
        return sourceObjectRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.SOURCE_OBJECT_NOT_FOUND));
    }
}
