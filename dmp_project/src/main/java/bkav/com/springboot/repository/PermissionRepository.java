package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.Permission;
import bkav.com.springboot.models.Entities.RoleGroup;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PermissionRepository extends JpaRepository<Permission, Long> {


    Permission findByNameRoleAndNamePermissionAndModulePermission(String nameRole, String namePer, String modulePer);

    List<Permission> findAllByDeleteFalse();

    boolean existsById(Long id);


    @Query(value = "SELECT * FROM permissions " +
            "WHERE tenant_id = :tenantId", nativeQuery = true)
    List<Permission> getALL(@Param("tenantId") String tenantId);

    @Query("SELECT p FROM Permission p WHERE p.delete = false AND p.tenant.tenantId = :tenantId")
    Page<Permission> findAllByDeleteFalseAndTenantId(@Param("tenantId") String tenantId, Pageable pageable);

    @Query(
            value =
                    "SELECT p.* " +
                            "FROM permissions p " +
                            "WHERE p.IsDelete = false " +
                            "AND p.NamePermission LIKE CONCAT('%', :name, '%') " +
                            "AND p.tenant_id = :tenantId",
            countQuery =
                    "SELECT COUNT(*) " +
                            "FROM permissions p " +
                            "WHERE p.IsDelete = false " +
                            "AND p.NamePermission LIKE CONCAT('%', :name, '%') " +
                            "AND p.tenant_id = :tenantId",
            nativeQuery = true
    )
    Page<Permission> findAllByDeleteFalseAndNamePermissionContainingAndTenantId(
            @Param("name") String name,
            @Param("tenantId") String tenantId,
            Pageable pageable
    );


    // Lấy permission không bị xóa theo ID và thuộc tenant
    @Query("SELECT p FROM Permission p " +
            "WHERE p.delete = false " +
            "AND p.id = :id " +
            "AND p.tenant.tenantId = :tenantId")
    Page<Permission> findAllByDeleteFalseAndIdAndTenantId(
            @Param("id") Long id,
            @Param("tenantId") String tenantId,
            Pageable pageable);


    // Phương thức hiện có, giữ nguyên
    @Query("SELECT p FROM Permission p WHERE p.id IN :ids AND p.tenant.tenantId = :tenantId")
    List<Permission> findAllByIdInAndTenant_TenantId(@Param("ids") List<Long> ids, @Param("tenantId") String tenantId);

    Optional<Permission> findByNamePermissionAndTenant_TenantId(String namePermission, String tenantId);

    @Query("SELECT p FROM Permission p WHERE p.tenant.tenantId = :tenantId")
    List<Permission> findAllByTenantId(@Param("tenantId") String tenantId);

    @Query(value = "SELECT p.* FROM permissions p " +
            "JOIN rolegrouppermission rp ON p.Id = rp.PermissionId " +
            "JOIN rolegroup r ON rp.RoleId = r.Id " +
            "WHERE r.Id IN (:roleIds) " +
            "AND p.IsDelete = 0 " +
            "AND r.tenant_id = :tenantId " +
            "AND p.tenant_id = :tenantId",
            nativeQuery = true)
    List<Permission> findPermissionsByRoleIds(
            @Param("roleIds") List<Long> roleIds,
            @Param("tenantId") String tenantId
    );


    @Query(value = "SELECT permissions.*, rolegroup.Id AS 'Role Id' " +
            "FROM permissions " +
            "JOIN rolegroup ON permissions.NameRole = rolegroup.Name " +
            "WHERE permissions.NamePermission LIKE CONCAT('%', :name, '%') " +
            "AND permissions.IsDelete = 0 " +
            "AND permissions.tenant_id = :tenantId " +
            "AND rolegroup.tenant_id = :tenantId",
            nativeQuery = true)
    List<Permission> permissionWithRoleId(
            @Param("name") String name,
            @Param("tenantId") String tenantId
    );
}
