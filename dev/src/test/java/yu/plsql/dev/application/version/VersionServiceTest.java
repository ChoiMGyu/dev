package yu.plsql.dev.application.version;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import yu.plsql.dev.application.diff.DiffService;
import yu.plsql.dev.application.version.dto.CreateVersionCommand;
import yu.plsql.dev.domain.source.entity.SourceObject;
import yu.plsql.dev.domain.source.enums.ObjectType;
import yu.plsql.dev.domain.source.repository.SourceObjectRepository;
import yu.plsql.dev.domain.user.repository.UserRepository;
import yu.plsql.dev.domain.version.entity.Version;
import yu.plsql.dev.domain.version.vo.DiffResult;

import java.util.List;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Transactional
class VersionServiceTest {

    @Autowired VersionService versionService;
    @Autowired DiffService diffService;
    @Autowired SourceObjectRepository sourceObjectRepository;
    @Autowired UserRepository userRepository;

    @Test
    @DisplayName("버전 생성 — 버전 번호 자동 증가")
    void createVersion_autoIncrement() {
        Long adminId = userRepository.findByUsername("admin").orElseThrow().getId();
        SourceObject src = sourceObjectRepository.save(
                SourceObject.register("TEST_PROC", ObjectType.PROCEDURE, "HR", adminId));

        Version v1 = versionService.createVersion(
                new CreateVersionCommand(src.getId(), "첫 번째 버전", adminId));
        Version v2 = versionService.createVersion(
                new CreateVersionCommand(src.getId(), "두 번째 버전", adminId));

        assertThat(v1.getVersionNumber()).isEqualTo(1);
        assertThat(v2.getVersionNumber()).isEqualTo(2);
    }

    @Test
    @DisplayName("버전 이력 조회 — 최신 순 정렬")
    void listVersions_orderedByVersionDesc() {
        Long adminId = userRepository.findByUsername("admin").orElseThrow().getId();
        SourceObject src = sourceObjectRepository.save(
                SourceObject.register("ORDER_TEST", ObjectType.FUNCTION, "HR", adminId));

        versionService.createVersion(new CreateVersionCommand(src.getId(), "v1", adminId));
        versionService.createVersion(new CreateVersionCommand(src.getId(), "v2", adminId));
        versionService.createVersion(new CreateVersionCommand(src.getId(), "v3", adminId));

        List<Version> versions = versionService.listVersions(src.getId());
        assertThat(versions).hasSize(3);
        assertThat(versions.get(0).getVersionNumber()).isEqualTo(3);
        assertThat(versions.get(2).getVersionNumber()).isEqualTo(1);
    }

    @Test
    @DisplayName("샘플 데이터의 두 버전 Diff — 변경 사항 존재")
    void diff_sampleData_hasChanges() {
        // DevDataInitializer가 생성한 GET_EMPLOYEE v1, v2 버전 사용
        List<SourceObject> sources = sourceObjectRepository.findAllRegistered();
        SourceObject empProc = sources.stream()
                .filter(s -> s.getObjectName().equals("GET_EMPLOYEE"))
                .findFirst().orElse(null);

        if (empProc == null) return; // DevDataInitializer가 동작 안 한 경우 skip

        List<Version> versions = versionService.listVersions(empProc.getId());
        if (versions.size() < 2) return;

        Version oldest = versions.get(versions.size() - 1);
        Version newest = versions.get(0);

        DiffResult result = diffService.diff(oldest.getId(), newest.getId());
        assertThat(result.getAddedCount() + result.getRemovedCount()).isPositive();
        assertThat(result.getObjectName()).isEqualTo("GET_EMPLOYEE");
    }
}
