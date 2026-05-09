package yu.plsql.dev.infrastructure.persistence.source;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import yu.plsql.dev.domain.source.entity.SourceObject;
import yu.plsql.dev.domain.source.enums.ObjectType;

import java.time.LocalDateTime;

@Entity
@Table(name = "vcs_source_objects",
        uniqueConstraints = @UniqueConstraint(columnNames = {"object_name", "object_type", "schema_name"}))
@Getter
@NoArgsConstructor
public class SourceObjectJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "object_name", nullable = false, length = 128)
    private String objectName;

    @Enumerated(EnumType.STRING)
    @Column(name = "object_type", nullable = false, length = 30)
    private ObjectType objectType;

    @Column(name = "schema_name", nullable = false, length = 128)
    private String schemaName;

    @Column(name = "registered_at", nullable = false)
    private LocalDateTime registeredAt;

    @Column(name = "registered_by")
    private Long registeredByUserId;

    public static SourceObjectJpaEntity from(SourceObject obj) {
        SourceObjectJpaEntity entity = new SourceObjectJpaEntity();
        entity.id = obj.getId();
        entity.objectName = obj.getObjectName();
        entity.objectType = obj.getObjectType();
        entity.schemaName = obj.getSchemaName();
        entity.registeredAt = obj.getRegisteredAt();
        entity.registeredByUserId = obj.getRegisteredByUserId();
        return entity;
    }

    public SourceObject toDomain() {
        return SourceObject.reconstruct(id, objectName, objectType, schemaName,
                registeredAt, registeredByUserId);
    }
}
