package yu.plsql.dev.domain.source.entity;

import lombok.Getter;
import yu.plsql.dev.domain.source.enums.ObjectType;

import java.time.LocalDateTime;

@Getter
public class SourceObject {

    private Long id;
    private String objectName;
    private ObjectType objectType;
    private String schemaName;
    private LocalDateTime registeredAt;
    private Long registeredByUserId;

    public static SourceObject register(String objectName, ObjectType objectType,
                                        String schemaName, Long userId) {
        SourceObject obj = new SourceObject();
        obj.objectName = objectName.toUpperCase();
        obj.objectType = objectType;
        obj.schemaName = schemaName.toUpperCase();
        obj.registeredAt = LocalDateTime.now();
        obj.registeredByUserId = userId;
        return obj;
    }

    public static SourceObject reconstruct(Long id, String objectName, ObjectType objectType,
                                           String schemaName, LocalDateTime registeredAt,
                                           Long registeredByUserId) {
        SourceObject obj = new SourceObject();
        obj.id = id;
        obj.objectName = objectName;
        obj.objectType = objectType;
        obj.schemaName = schemaName;
        obj.registeredAt = registeredAt;
        obj.registeredByUserId = registeredByUserId;
        return obj;
    }
}
