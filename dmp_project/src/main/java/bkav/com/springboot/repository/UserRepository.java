package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.Departments;
import bkav.com.springboot.models.Entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    @Query(value = "select * from users where username= ?1",nativeQuery = true)
    User getByUsername(String username);

    @Query( value = "select * from users where Id not in (select user_id from user_in_dept where dept_id = :id)",nativeQuery = true )
    List<User> getListUserNotInDept(@Param("id") Long id);

    Boolean existsByUsername(String username);

    List<User> findAllByIdIn(List<Long> ids);

    Boolean existsByEmail(String email);

    boolean existsById(Long id);

    Optional<User> findByEmail(String email);

    Page<User> findAllByDeleteFalseAndUsernameContaining(String name, Pageable pageable);

    Page<User> findAllByDeleteFalse(Pageable pageable);

    List<User> findAllByDeleteFalse();

    List<User> findAllByDeleteFalseAndId(Long id);

    User findUserById (Long id);

    User findUserByIdAndDepartmentid(Long id , Long dept);

    @Query(value = "select user_id from user_in_dept where user_id = :id and dept_id = :dept_id",nativeQuery = true)
    Long findUserIdByUserAndDept(Long id, Long dept_id);

    @Query(value = "select * from users u  where  u.Status = 1 ", nativeQuery = true)
    List<User> finUserServiceAndDepartment(@Param("id") Long id);

    @Query(value = "SELECT * FROM users where UserName= :name", nativeQuery = true)
    User findUserByName(@Param("name") String name);
    @Query(value = "SELECT * FROM users where UserName= :name and Status = 1", nativeQuery = true)
    List<User> findUserByUseName(@Param("name") String name);
    @Query(value = "select user_id from user_in_dept where user_id = :id",nativeQuery = true)
    Long findUserIdByUserAndDept1(@Param("id") Long id);

    @Query( value = "select * from users",nativeQuery = true )
    List<User> getALL();
    @Query(value = "select count(*) from users where UserName = :username and Email = :email and mobile  = :mobile",nativeQuery = true)
    int checkUserExists(String username, String email, String mobile);
    @Query(value = "SELECT rg.Name FROM userrolegroup urg JOIN rolegroup rg ON urg.RoleId = rg.Id WHERE urg.UserId = :userId", nativeQuery = true)
    List<String> getNameOfRolesByUserId(@Param("userId") Long userId);

//    @Query(value = "SELECT p.Name FROM position p JOIN user_department_position_jobtitle udpj ON p.id = udpj.position_id WHERE udpj.user_id = ?1 and udpj.department_id = ?2", nativeQuery = true)
//    String getNameOfPositionByUserId(Long user_id, Long department_id);
//    @Query(value = "SELECT j.JobTitlesName FROM jobtitles j JOIN user_department_position_jobtitle udpj ON j.JobTitlesId = udpj.jobtitle_id WHERE udpj.user_id = ?1 and udpj.department_id = ?2", nativeQuery = true)
//    String getNameOfJobtitleByUserId(Long user_id , Long department_id);
//
//    @Query(value = "SELECT jobtitle_id FROM user_department_position_jobtitle where user_id = ?1 and department_id = ?2", nativeQuery = true)
//    Long getJobtitleId(Long user_id , Long department_id);
//
//    @Query(value = "SELECT position_id FROM user_department_position_jobtitle where user_id = ?1 and department_id = ?2", nativeQuery = true)
//    Long getPositionId(Long user_id , Long department_id);

    @Query(value = "SELECT dp.name " +
            "FROM user_department udp " +
            "JOIN department dp ON udp.DepartmentId = dp.id " +
            "WHERE udp.UserId = ?1", nativeQuery = true)
    List<String> getNameOfDeptByUserId(Long userId);
//    @Query(value = "SELECT * FROM users JOIN user_department ON users.Id = user_department.UserId WHERE (:name is null or users.UserName like %:name%) and user_department.DepartmentId = :DepartmentId ", nativeQuery = true)
//    Page<User> findUserByDepartment (@Param("DepartmentId") Long DepartmentId, @Param("name") String name, Pageable pageable);

    @Query(value = "SELECT * FROM users u " +
            "JOIN user_department ud ON u.Id = ud.UserId " +
            "AND ud.DepartmentID = :departmentId " +
            "AND u.tenant_id = :tenantId",
            countQuery = "SELECT COUNT(*) FROM users u " +
                    "JOIN user_department ud ON u.Id = ud.UserId " +
                    "WHERE ud.DepartmentID = :departmentId " +
                    "AND u.tenant_id = :tenantId",
            nativeQuery = true)
    Page<User> findUserByDepartment(
            @Param("departmentId") Long departmentId,
            @Param("tenantId") String tenantId,
            Pageable pageable
    );


    @Modifying
    @Transactional
    @Query(value = "DELETE FROM user_department_position_jobtitle WHERE user_id = :user_id", nativeQuery = true)
    void deleteRelationShipByUser(@Param("user_id") Long user_id);
//    @Query(value = "SELECT * FROM users WHERE (:name is null OR LOWER(users.UserName) LIKE LOWER(CONCAT('%', :name, '%'))) AND IsDelete = false", nativeQuery = true)
//    Page<User> search(@Param("name") String name, Pageable pageable);

    @Query(value = "SELECT * FROM users WHERE (:name IS NULL OR LOWER(UserName) LIKE LOWER(CONCAT('%', :name, '%'))) AND IsDelete = false AND tenant_id = :tenantId", nativeQuery = true)
    Page<User> search(@Param("name") String name, @Param("tenantId") String tenantId, Pageable pageable);

    List<User> findBySsoFalse();



    @Query("SELECT u FROM User u WHERE u.tenant.tenantId = :tenantId AND u.delete = false")
    Page<User> findByTenantIdAndNotDeleted(@Param("tenantId") String tenantId, Pageable pageable);

    @Query("SELECT u FROM User u WHERE (:id IS NULL OR u.id = :id) " +
            "AND (:fullname IS NULL OR LOWER(u.fullname) LIKE LOWER(CONCAT('%', :fullname, '%')))" +
            " AND u.tenant.tenantId = :tenantId")
    Page<User> findUsers(@Param("id") Long id,
                         @Param("fullname") String fullname,
                         @Param("tenantId") String tenantId,
                         Pageable pageable);

    boolean existsByUsernameOrEmail(String username, String email);



    @Query(value = "SELECT r.id " +
            "FROM users u " +
            "JOIN userrolegroup ur ON u.id = ur.UserId " +
            "JOIN rolegroup r ON ur.RoleId = r.id " +
            "WHERE u.id = :userId " +
            "AND u.tenant_id = r.tenant_id " +
            "AND u.tenant_id = :tenant", nativeQuery = true)
    List<String> findRolesByUserId(
            @Param("userId") Long userId,
            @Param("tenant") String tenant
    );

    @Query(value = "SELECT * FROM users u " +
            "WHERE u.id NOT IN " +
            "(SELECT ud.UserId FROM user_department ud WHERE ud.DepartmentID = :departmentId) " +
            "AND u.tenant_id = :tenantId",
            countQuery = "SELECT COUNT(*) FROM users u " +
                    "WHERE u.id NOT IN (SELECT ud.UserId FROM user_department ud WHERE ud.DepartmentID = :departmentId) " +
                    "AND u.tenant_id = :tenantId",
            nativeQuery = true)
    Page<User> findByTenantIdAndNotInDepartment(
            @Param("departmentId") Long departmentId,
            @Param("tenantId") String tenantId,
            Pageable pageable);

    @Query(value = "SELECT * FROM department d " +
            "WHERE d.id NOT IN " +
            "(SELECT ud.DepartmentID FROM user_department ud WHERE ud.UserId = :userId) " +
            "AND d.tenant_id = :tenantId",
            countQuery = "SELECT COUNT(*) FROM departments d " +
                    "WHERE d.id NOT IN " +
                    "(SELECT ud.DepartmentID FROM user_department ud WHERE ud.UserId = :userId) " +
                    "AND d.tenant_id = :tenantId",
            nativeQuery = true)
    Page<Departments> findDepartmentsUserNotIn(
            @Param("userId") Long userId,
            @Param("tenantId") String tenantId,
            Pageable pageable);




}
