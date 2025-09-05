package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.Tenant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TenantRepository extends JpaRepository<Tenant, String> {
    Optional<Tenant> findByName(String name);

    boolean existsByName(String name);

    @Query("SELECT t.dbName FROM Tenant t WHERE t.dbName LIKE 'hosp%_db' ORDER BY LENGTH(t.dbName) DESC, t.dbName DESC")
    List<String> findLastDbName();

    @Query("SELECT t FROM Tenant t WHERE " +
            "(:name IS NULL OR LOWER(t.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
            "(:isActive IS NULL OR t.isActive = :isActive) AND " +
            "(:tenantId IS NULL OR t.tenantId = :tenantId)")
    Page<Tenant> fullSearchTenantsAndName(
            @Param("name") String name,
            @Param("isActive") Boolean isActive,
            @Param("tenantId") String tenantId,
            Pageable pageable);


}
