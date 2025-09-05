package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.Explorer;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ExplorerRepository extends JpaRepository<Explorer, Long> {
    @Query(value = "SELECT e.* FROM gvn_explorer e " +
            "JOIN tenants t ON e.tenant_id = t.tenant_id " +
            "WHERE (:id IS NULL OR e.id = :id) AND e.tenant_id = :tenantId",
            nativeQuery = true)
    Page<Explorer> findExplorer(@Param("id") Long id,
                                @Param("tenantId") String tenantId,
                                Pageable pageable);

    List<Explorer> findByTagId(Long tagId);

    boolean existsByParentId(Long parentId);

}
