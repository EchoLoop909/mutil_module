package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.Pages;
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
public interface RoleRepository extends JpaRepository<RoleGroup, Long> {

    Page<RoleGroup> findAllByDeleteFalseAndNameContaining(String name, Pageable pageable);

    Page<RoleGroup> findAllByDeleteFalseAndId(Long id, Pageable pageable);

    @Query(value = "select RoleId from RoleGroupUsers where UserId = ?1",nativeQuery = true)
    List<Long> getAllRoleGroupIdByUserId(Long userid);



    Page<RoleGroup> findAllByDeleteFalse(Pageable pageable);

    Optional<RoleGroup> findByName(String name);

    List<RoleGroup> findAllByDeleteFalse();

    boolean existsById(Long id);

    RoleGroup findByNameIgnoreCase(String name);

    @Query(value = "select *  from rolegroup where Name like %:name% ", nativeQuery = true)
    RoleGroup findbyname (@Param("name") String name);

    @Query(value = "select * from rolegroup where Id = :Id", nativeQuery = true)
    RoleGroup findbyID (@Param("Id") Long Id);

    Page<RoleGroup> findAllByTenant_TenantId(String tenantId, Pageable pageable);


    Optional<RoleGroup> findByNameAndTenant_TenantId(String name, String tenantId);

    @Query("SELECT rg FROM RoleGroup rg WHERE rg.name = :nameRole AND rg.tenant.tenantId = :tenantId")
    RoleGroup findByNameAndTenant(@Param("nameRole") String nameRole, @Param("tenantId") String tenantId);

    Page<RoleGroup> findAllByDeleteFalseAndIdAndNameContaining(Long id, String name, Pageable pageable);

}
