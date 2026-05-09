package yu.plsql.dev.infrastructure.persistence.version;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import yu.plsql.dev.domain.version.entity.Version;

import java.time.LocalDateTime;

@Entity
@Table(name = "vcs_versions",
        uniqueConstraints = @UniqueConstraint(columnNames = {"source_object_id", "version_number"}))
@Getter
@NoArgsConstructor
public class VersionJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "source_object_id", nullable = false)
    private Long sourceObjectId;

    @Column(name = "version_number", nullable = false)
    private Integer versionNumber;

    @Column(name = "source_content", nullable = false, columnDefinition = "VARCHAR(100000)")
    private String sourceContent;

    @Column(name = "commit_message", length = 500)
    private String commitMessage;

    @Column(name = "author_id", nullable = false)
    private Long authorId;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public static VersionJpaEntity from(Version version) {
        VersionJpaEntity entity = new VersionJpaEntity();
        entity.id = version.getId();
        entity.sourceObjectId = version.getSourceObjectId();
        entity.versionNumber = version.getVersionNumber();
        entity.sourceContent = version.getSourceContent();
        entity.commitMessage = version.getCommitMessage();
        entity.authorId = version.getAuthorId();
        entity.createdAt = version.getCreatedAt();
        return entity;
    }

    public Version toDomain() {
        return Version.reconstruct(id, sourceObjectId, versionNumber,
                sourceContent, commitMessage, authorId, createdAt);
    }
}
