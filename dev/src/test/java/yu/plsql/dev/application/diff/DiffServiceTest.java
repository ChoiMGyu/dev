package yu.plsql.dev.application.diff;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import yu.plsql.dev.common.util.DiffUtil;
import yu.plsql.dev.domain.source.enums.ObjectType;
import yu.plsql.dev.domain.version.vo.DiffLine;
import yu.plsql.dev.domain.version.vo.DiffResult;
import yu.plsql.dev.domain.version.vo.DiffType;

import static org.assertj.core.api.Assertions.*;

/**
 * DiffUtil 단위 테스트 — Spring 컨텍스트 없이 순수 Java 검증
 */
class DiffServiceTest {

    @Test
    @DisplayName("동일한 소스 — diff 없음")
    void diff_identical_noChanges() {
        String content = "PROCEDURE FOO AS\nBEGIN\n  NULL;\nEND;";
        DiffResult result = DiffUtil.compute(1L, 2L, content, content, "FOO", ObjectType.PROCEDURE);

        assertThat(result.getAddedCount()).isZero();
        assertThat(result.getRemovedCount()).isZero();
        assertThat(result.getUnchangedCount()).isEqualTo(4);
        assertThat(result.getLines()).allMatch(l -> l.getType() == DiffType.UNCHANGED);
    }

    @Test
    @DisplayName("줄 추가 감지")
    void diff_lineAdded_detected() {
        String v1 = "LINE1\nLINE2\nLINE3";
        String v2 = "LINE1\nLINE2\nNEW_LINE\nLINE3";

        DiffResult result = DiffUtil.compute(1L, 2L, v1, v2, "TEST", ObjectType.FUNCTION);

        assertThat(result.getAddedCount()).isEqualTo(1);
        assertThat(result.getRemovedCount()).isZero();
        assertThat(result.getLines())
                .filteredOn(l -> l.getType() == DiffType.ADDED)
                .extracting(DiffLine::getContent)
                .containsExactly("NEW_LINE");
    }

    @Test
    @DisplayName("줄 삭제 감지")
    void diff_lineRemoved_detected() {
        String v1 = "LINE1\nLINE2\nLINE3";
        String v2 = "LINE1\nLINE3";

        DiffResult result = DiffUtil.compute(1L, 2L, v1, v2, "TEST", ObjectType.PROCEDURE);

        assertThat(result.getRemovedCount()).isEqualTo(1);
        assertThat(result.getAddedCount()).isZero();
        assertThat(result.getLines())
                .filteredOn(l -> l.getType() == DiffType.REMOVED)
                .extracting(DiffLine::getContent)
                .containsExactly("LINE2");
    }

    @Test
    @DisplayName("실제 PL/SQL 소스 변경 — 파라미터 추가")
    void diff_realPlsql_parameterAdded() {
        String v1 = """
                PROCEDURE GET_EMPLOYEE(
                    p_emp_id IN  NUMBER,
                    p_name   OUT VARCHAR2
                ) AS
                BEGIN
                    SELECT emp_name INTO p_name
                      FROM employees
                     WHERE emp_id = p_emp_id;
                END GET_EMPLOYEE;""";

        String v2 = """
                PROCEDURE GET_EMPLOYEE(
                    p_emp_id IN  NUMBER,
                    p_name   OUT VARCHAR2,
                    p_dept   OUT VARCHAR2
                ) AS
                BEGIN
                    SELECT e.emp_name, d.dept_name
                      INTO p_name, p_dept
                      FROM employees e
                      JOIN departments d ON e.dept_id = d.dept_id
                     WHERE e.emp_id = p_emp_id;
                END GET_EMPLOYEE;""";

        DiffResult result = DiffUtil.compute(1L, 2L, v1, v2, "GET_EMPLOYEE", ObjectType.PROCEDURE);

        assertThat(result.getAddedCount()).isPositive();
        assertThat(result.getRemovedCount()).isPositive();
        assertThat(result.getObjectName()).isEqualTo("GET_EMPLOYEE");
        assertThat(result.getObjectType()).isEqualTo(ObjectType.PROCEDURE);
        assertThat(result.getLines()).isNotEmpty();

        // 추가된 줄에 p_dept 파라미터가 포함되어야 함
        assertThat(result.getLines())
                .filteredOn(l -> l.getType() == DiffType.ADDED)
                .extracting(DiffLine::getContent)
                .anyMatch(c -> c.contains("p_dept"));
    }

    @Test
    @DisplayName("빈 소스에서 내용 추가")
    void diff_emptyToContent() {
        String v1 = "";
        String v2 = "PROCEDURE FOO AS\nBEGIN NULL; END;";

        DiffResult result = DiffUtil.compute(1L, 2L, v1, v2, "FOO", ObjectType.PROCEDURE);

        assertThat(result.getAddedCount()).isPositive();
        assertThat(result.getRemovedCount()).isZero();
    }

    @Test
    @DisplayName("DiffResult 메타데이터 정확성 검증")
    void diff_metadata_correct() {
        String v1 = "A\nB\nC";
        String v2 = "A\nX\nC";

        DiffResult result = DiffUtil.compute(10L, 20L, v1, v2, "MY_OBJ", ObjectType.VIEW);

        assertThat(result.getFromVersionId()).isEqualTo(10L);
        assertThat(result.getToVersionId()).isEqualTo(20L);
        assertThat(result.getObjectName()).isEqualTo("MY_OBJ");
        assertThat(result.getObjectType()).isEqualTo(ObjectType.VIEW);
    }
}
