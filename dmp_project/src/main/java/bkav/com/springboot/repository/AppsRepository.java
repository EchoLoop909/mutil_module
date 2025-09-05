package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.Apps;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AppsRepository extends JpaRepository<Apps, Long> {
    boolean existsByName(String name);

    @Query(value = "SELECT e.* FROM gvn_apps e " +
            "JOIN tenants t ON e.tenant_id = t.tenant_id " +
            "WHERE (:id IS NULL OR e.id = :id)" +
            " AND (:name IS NULL OR e.name LIKE CONCAT('%', :name, '%'))" +
            " AND (:tenantId IS NULL OR t.tenant_id = :tenantId)",
            nativeQuery = true)
    Page<Apps> findApps(@Param("id") Long id,
                                @Param("name") String name,
                                @Param("tenantId") String tenantId,
                                Pageable pageable);
}
