package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.Dashbroards;
import bkav.com.springboot.models.Entities.Datawarehouse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DashbroardsRepository extends JpaRepository<Dashbroards,Long> {
    boolean existsByName(String name);

    @Query(value = "SELECT e.* FROM gvn_dashbroards e " +
            "JOIN tenants t ON e.tenant_id = t.tenant_id " +
            "WHERE (:id IS NULL OR e.id = :id)" +
            " AND (:name IS NULL OR e.name LIKE CONCAT('%', :name, '%'))" +
            " AND (:status IS NULL OR e.status = :status)" +
            " AND (:tenantId IS NULL OR t.tenant_id = :tenantId)",
            nativeQuery = true)
    Page<Dashbroards> findDashbroards(@Param("id") Long id,
                                          @Param("name") String name,
                                            @Param("status") String status,
                                          @Param("tenantId") String tenantId,
                                          Pageable pageable);
}
