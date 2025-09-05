package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.Departments;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public interface DepartsmentRepository extends JpaRepository<Departments, Long> {

    Boolean existsByCode(String code);

    @Query(value = "SELECT COUNT(*) FROM department WHERE id = :id AND tenant_id = :tenantId", nativeQuery = true)
    int count(@Param("id") Long id, @Param("tenantId") String tenantId);

    Optional<Departments> findByDepartmentPath(String departmentPath);

    @Query(value = "SELECT COUNT(*) FROM department WHERE departmentpath = :departmentpath AND tenant_id = :tenantId", nativeQuery = true)
    Long countDeptmentExits(@Param("departmentpath") String deptpath, @Param("tenantId") String tenantId);


    @Query(value = "SELECT * FROM department WHERE (:name IS NULL OR name LIKE %:name%) AND (:status IS NULL OR status = :status) AND tenant_id = :tenantId", nativeQuery = true)
    Page<Departments> findDepartment(@Param("status") Boolean status, @Param("name") String name, @Param("tenantId") String tenantId, Pageable pageable);

    @Query(value = "SELECT * FROM department JOIN user_department ON department.id = user_department.DepartmentId WHERE user_department.UserId = :UserId AND department.tenant_id = :tenantId", nativeQuery = true)
    Page<Departments> findDepartmentByUserId(@Param("UserId") Long UserId, @Param("tenantId") String tenantId, Pageable pageable);

    @Modifying
    @Query(value = "DELETE FROM user_department WHERE DepartmentId = ?1", nativeQuery = true)
    void deleteCommonTable(Long DepartmentId);

    @Modifying
    @Query(value = "DELETE FROM user_department WHERE DepartmentId = ?1 AND UserId = ?2", nativeQuery = true)
    void deleteCommonTableUD(Long DepartmentId, Long userId);

    @Modifying
    @Query(value = "INSERT INTO user_department (`UserId`,`DepartmentId`) VALUES (?1, ?2)", nativeQuery = true)
    void insertUserToDepartment(Long userId, Long departmentId);

    @Modifying
    @Transactional
    @Query(value = "INSERT INTO user_department_position_jobtitle (`department_id`, `position_id`, `user_id`, `status`, `jobtitle_id`) " +
            "SELECT ?1, ?2, ?3, ?4, ?5 FROM DUAL WHERE NOT EXISTS (" +
            "SELECT 1 FROM user_department_position_jobtitle WHERE department_id = ?1 AND user_id = ?3 " +
            "AND ((position_id IS NULL AND ?2 IS NULL) OR (position_id = ?2)) " +
            "AND ((jobtitle_id IS NULL AND ?5 IS NULL) OR (jobtitle_id = ?5))" +
            ")", nativeQuery = true)
    void insertUserToDept(Long departmentId, Long position_id, Long user_id, Boolean status, Long jobtitle_id);

    @Modifying
    @Transactional
    @Query(value = "INSERT IGNORE INTO user_department(`UserId`,`DepartmentId`) VALUES (?1, ?2)", nativeQuery = true)
    void insertUserToUD(Long userId, Long departmentId);

    @Modifying
    @Transactional
    @Query(value = "DELETE t1 FROM user_department_position_jobtitle t1 JOIN " +
            "(SELECT id FROM user_department_position_jobtitle WHERE user_id = :userId AND department_id = :deptId) t2 ON t1.id = t2.id", nativeQuery = true)
    void deleteRelationShipByUserAnDept(@Param("userId") Long userId, @Param("deptId") Long deptId);

    @Query(value = "SELECT * FROM department WHERE status = false AND name LIKE %:name% AND tenant_id = :tenantId " +
            "UNION SELECT * FROM department WHERE status = false AND domain LIKE '%000.00.00%' AND tenant_id = :tenantId " +
            "UNION SELECT * FROM department WHERE status = false AND domain LIKE '%000%' AND id IN (SELECT DISTINCT parent_id FROM department WHERE name LIKE %:name%) AND tenant_id = :tenantId " +
            "UNION SELECT * FROM department WHERE status = false AND domain LIKE '%000.00%' AND id IN (SELECT DISTINCT parent_id FROM department WHERE name LIKE %:name%) AND tenant_id = :tenantId " +
            "UNION SELECT * FROM department WHERE status = false AND domain LIKE '%000.00%' AND id IN (SELECT DISTINCT parent_id FROM department WHERE domain LIKE '%000%' AND id IN (SELECT DISTINCT parent_id FROM department WHERE name LIKE %:name%)) AND tenant_id = :tenantId",
            nativeQuery = true)
    Page<Departments> getAllDeptAndparentWithName1(@Param("name") String name, @Param("tenantId") String tenantId, Pageable pageable);

    @Query(value = "SELECT * FROM department WHERE status = true AND name LIKE %:name% AND tenant_id = :tenantId " +
            "UNION SELECT * FROM department WHERE status = true AND domain LIKE '%000.00.00%' AND tenant_id = :tenantId " +
            "UNION SELECT * FROM department WHERE status = true AND domain LIKE '%000%' AND id IN (SELECT DISTINCT parent_id FROM department WHERE name LIKE %:name%) AND tenant_id = :tenantId " +
            "UNION SELECT * FROM department WHERE status = true AND domain LIKE '%000.00%' AND id IN (SELECT DISTINCT parent_id FROM department WHERE name LIKE %:name%) AND tenant_id = :tenantId " +
            "UNION SELECT * FROM department WHERE status = true AND domain LIKE '%000.00%' AND id IN (SELECT DISTINCT parent_id FROM department WHERE domain LIKE '%000%' AND id IN (SELECT DISTINCT parent_id FROM department WHERE name LIKE %:name%)) AND tenant_id = :tenantId",
            nativeQuery = true)
    Page<Departments> getAllDeptAndparentWithName(@Param("name") String name, @Param("tenantId") String tenantId, Pageable pageable);

    @Query(value = "SELECT * FROM department WHERE id = ?1", nativeQuery = true)
    Departments findDepartmentById(Long id);

    @Query(value = "SELECT d.* FROM department d " +
            "JOIN department_dynamic dd ON d.id = dd.DepartmentID " +
            "JOIN edoc_dynamiccontact dy ON dd.DynamicID = dy.id " +
            "WHERE dy.id = :unit AND (:status IS NULL OR d.status = :status) AND d.tenant_id = :tenantId", nativeQuery = true)
    Page<Departments> findAllCus(@Param("unit") Long unit, @Param("tenantId") String tenantId, @Param("status") Boolean status, Pageable pageable);

    @Query(value = "SELECT d.* FROM department d " +
            "JOIN department_dynamic dd ON d.id = dd.DepartmentID " +
            "JOIN edoc_dynamiccontact dy ON dd.DynamicID = dy.id " +
            "WHERE dy.id = :unit AND (:name IS NULL OR d.name LIKE %:name%) AND (:status IS NULL OR d.status = :status) AND d.tenant_id = :tenantId", nativeQuery = true)
    Page<Departments> search(@Param("unit") Long unit, @Param("status") Boolean status, @Param("name") String name, Pageable pageable, @Param("tenantId") String tenantId);

    @Query(value = "SELECT * FROM department WHERE (:status IS NULL OR status = :status) AND tenant_id = :tenantId", nativeQuery = true)
    Page<Departments> findAllBySatus(@Param("status") Boolean status, Pageable pageable, @Param("tenantId") String tenantId);

    @Query("SELECT d FROM Departments d WHERE d.tenant.tenantId = :tenantId")
    Page<Departments> findByTenant_TenantId(@Param("tenantId") String tenantId, Pageable pageable);


}
