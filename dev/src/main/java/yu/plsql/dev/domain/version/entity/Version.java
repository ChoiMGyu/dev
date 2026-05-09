package yu.plsql.dev.domain.version.entity;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class Version {

    private Long id;
    private Long sourceObjectId;
    private Integer versionNumber;
    private String sourceContent;
    private String commitMessage;
    private Long authorId;
    private LocalDateTime createdAt;

    public static Version create(Long sourceObjectId, Integer nextVersionNumber,
                                 String sourceContent, String commitMessage, Long authorId) {
        Version v = new Version();
        v.sourceObjectId = sourceObjectId;
        v.versionNumber = nextVersionNumber;
        v.sourceContent = sourceContent;
        v.commitMessage = commitMessage;
        v.authorId = authorId;
        v.createdAt = LocalDateTime.now();
        return v;
    }

    public static Version reconstruct(Long id, Long sourceObjectId, Integer versionNumber,
                                      String sourceContent, String commitMessage,
                                      Long authorId, LocalDateTime createdAt) {
        Version v = new Version();
        v.id = id;
        v.sourceObjectId = sourceObjectId;
        v.versionNumber = versionNumber;
        v.sourceContent = sourceContent;
        v.commitMessage = commitMessage;
        v.authorId = authorId;
        v.createdAt = createdAt;
        return v;
    }
}
