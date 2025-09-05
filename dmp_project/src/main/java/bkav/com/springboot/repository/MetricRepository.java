package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.Metric;
import bkav.com.springboot.models.Entities.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MetricRepository extends JpaRepository<Metric, Long> {

    Page<Metric> findByNameContainingIgnoreCase(String name, Pageable pageable);

    @Query("SELECT DISTINCT t FROM Metric t WHERE " +
            "(:id IS NULL OR t.id = :id) " +
            "AND t.tenant.tenantId = :tenantId")
    Page<Metric> findByIDAndTenant(
            @Param("id") Long id,
            @Param("tenantId") String tenantId,
            Pageable pageable
    );

}
