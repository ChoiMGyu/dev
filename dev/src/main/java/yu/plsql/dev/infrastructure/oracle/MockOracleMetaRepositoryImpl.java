package yu.plsql.dev.infrastructure.oracle;

import org.springframework.stereotype.Repository;
import yu.plsql.dev.domain.source.enums.ObjectType;
import yu.plsql.dev.domain.source.model.OracleObjectInfo;
import yu.plsql.dev.domain.source.repository.OracleMetaRepository;

import java.util.List;
import java.util.Map;

/**
 * 개발/테스트 환경용 Mock 구현체.
 * 실 Oracle 연결 없이 현실적인 PL/SQL 샘플 데이터를 반환한다.
 */
@Repository
public class MockOracleMetaRepositoryImpl implements OracleMetaRepository {

    private static final String DEFAULT_SCHEMA = "HR";

    private static final List<OracleObjectInfo> MOCK_OBJECTS = List.of(
            new OracleObjectInfo("GET_EMPLOYEE",       ObjectType.PROCEDURE,    DEFAULT_SCHEMA),
            new OracleObjectInfo("CALC_BONUS",         ObjectType.FUNCTION,     DEFAULT_SCHEMA),
            new OracleObjectInfo("HR_PKG",             ObjectType.PACKAGE,      DEFAULT_SCHEMA),
            new OracleObjectInfo("HR_PKG",             ObjectType.PACKAGE_BODY, DEFAULT_SCHEMA),
            new OracleObjectInfo("TRG_EMPLOYEE_AUDIT", ObjectType.TRIGGER,      DEFAULT_SCHEMA),
            new OracleObjectInfo("V_ACTIVE_EMPLOYEES", ObjectType.VIEW,         DEFAULT_SCHEMA),
            new OracleObjectInfo("UPDATE_SALARY",      ObjectType.PROCEDURE,    DEFAULT_SCHEMA),
            new OracleObjectInfo("GET_DEPT_INFO",      ObjectType.FUNCTION,     DEFAULT_SCHEMA)
    );

    private static final Map<String, String> MOCK_SOURCES = Map.of(
            "GET_EMPLOYEE|PROCEDURE",
            """
            PROCEDURE GET_EMPLOYEE(
                p_emp_id IN  NUMBER,
                p_name   OUT VARCHAR2
            ) AS
            BEGIN
                SELECT emp_name
                  INTO p_name
                  FROM employees
                 WHERE emp_id = p_emp_id;
            END GET_EMPLOYEE;
            """,

            "CALC_BONUS|FUNCTION",
            """
            FUNCTION CALC_BONUS(
                p_emp_id    IN NUMBER,
                p_year      IN NUMBER
            ) RETURN NUMBER AS
                v_salary    NUMBER;
                v_bonus     NUMBER;
            BEGIN
                SELECT salary INTO v_salary
                  FROM employees
                 WHERE emp_id = p_emp_id;

                v_bonus := v_salary * 0.1;
                RETURN v_bonus;
            END CALC_BONUS;
            """,

            "HR_PKG|PACKAGE",
            """
            PACKAGE HR_PKG AS
                PROCEDURE hire_employee(
                    p_name    IN VARCHAR2,
                    p_dept_id IN NUMBER,
                    p_salary  IN NUMBER
                );
                FUNCTION  get_headcount(p_dept_id IN NUMBER) RETURN NUMBER;
            END HR_PKG;
            """,

            "HR_PKG|PACKAGE_BODY",
            """
            PACKAGE BODY HR_PKG AS
                PROCEDURE hire_employee(
                    p_name    IN VARCHAR2,
                    p_dept_id IN NUMBER,
                    p_salary  IN NUMBER
                ) AS
                BEGIN
                    INSERT INTO employees(emp_name, dept_id, salary)
                    VALUES (p_name, p_dept_id, p_salary);
                    COMMIT;
                END hire_employee;

                FUNCTION get_headcount(p_dept_id IN NUMBER) RETURN NUMBER AS
                    v_cnt NUMBER;
                BEGIN
                    SELECT COUNT(*) INTO v_cnt
                      FROM employees
                     WHERE dept_id = p_dept_id;
                    RETURN v_cnt;
                END get_headcount;
            END HR_PKG;
            """,

            "TRG_EMPLOYEE_AUDIT|TRIGGER",
            """
            TRIGGER TRG_EMPLOYEE_AUDIT
            AFTER INSERT OR UPDATE OR DELETE ON employees
            FOR EACH ROW
            BEGIN
                IF INSERTING THEN
                    INSERT INTO audit_log(action, emp_id, action_date)
                    VALUES ('INSERT', :NEW.emp_id, SYSDATE);
                ELSIF UPDATING THEN
                    INSERT INTO audit_log(action, emp_id, action_date)
                    VALUES ('UPDATE', :OLD.emp_id, SYSDATE);
                ELSE
                    INSERT INTO audit_log(action, emp_id, action_date)
                    VALUES ('DELETE', :OLD.emp_id, SYSDATE);
                END IF;
            END TRG_EMPLOYEE_AUDIT;
            """,

            "V_ACTIVE_EMPLOYEES|VIEW",
            """
            SELECT e.emp_id,
                   e.emp_name,
                   e.salary,
                   d.dept_name,
                   e.hire_date
              FROM employees e
              JOIN departments d ON e.dept_id = d.dept_id
             WHERE e.active = 'Y'
             ORDER BY e.emp_name
            """,

            "UPDATE_SALARY|PROCEDURE",
            """
            PROCEDURE UPDATE_SALARY(
                p_emp_id    IN NUMBER,
                p_new_salary IN NUMBER
            ) AS
            BEGIN
                UPDATE employees
                   SET salary = p_new_salary
                 WHERE emp_id = p_emp_id;
                COMMIT;
            END UPDATE_SALARY;
            """,

            "GET_DEPT_INFO|FUNCTION",
            """
            FUNCTION GET_DEPT_INFO(p_dept_id IN NUMBER)
            RETURN VARCHAR2 AS
                v_name VARCHAR2(100);
            BEGIN
                SELECT dept_name INTO v_name
                  FROM departments
                 WHERE dept_id = p_dept_id;
                RETURN v_name;
            END GET_DEPT_INFO;
            """
    );

    @Override
    public List<OracleObjectInfo> findAllObjects(String schemaName) {
        if (schemaName == null || schemaName.isBlank()) return MOCK_OBJECTS;
        return MOCK_OBJECTS.stream()
                .filter(o -> o.getSchemaName().equalsIgnoreCase(schemaName))
                .toList();
    }

    @Override
    public List<OracleObjectInfo> findByType(String schemaName, ObjectType type) {
        return findAllObjects(schemaName).stream()
                .filter(o -> o.getObjectType() == type)
                .toList();
    }

    @Override
    public String fetchSourceContent(String schema, String name, ObjectType type) {
        String key = name.toUpperCase() + "|" + type.name();
        return MOCK_SOURCES.getOrDefault(key,
                "-- 소스를 찾을 수 없습니다: " + name + " (" + type + ")");
    }
}
