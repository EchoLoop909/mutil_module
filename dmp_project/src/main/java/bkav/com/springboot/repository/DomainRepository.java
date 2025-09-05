package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.Domain;
import bkav.com.springboot.models.Entities.Glossary;
import bkav.com.springboot.models.Entities.Workspace;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;


public interface DomainRepository extends JpaRepository<Domain, Long> {
    boolean existsByName(String name);
    Page<Domain> findByNameContainingIgnoreCase(String name, Pageable pageable);

    @Query(
            value = "SELECT g.* FROM gvn_domain g " +
                    "WHERE (:name IS NULL OR TRIM(:name) = '' " +
                    "       OR LOWER(g.name) LIKE LOWER(CONCAT('%', :name, '%'))) " +
                    "  AND (:tenantId IS NULL OR g.tenant_id = :tenantId)",
            nativeQuery = true
    )
    List<Domain> findGlossary(@Param("name") String name,
                                @Param("tenantId") String tenantId);


    @EntityGraph(attributePaths = "domainManage") // EAGER OneToOne an toàn với paging
    @Query("select d " +
            "from Domain d " +
            "where (:tenantId is null or d.tenant.tenantId = :tenantId) " +
            "  and (:id is null or d.id = :id) " +
            "  and (:name is null or lower(d.name) like lower(concat('%', :name, '%')))")
    Page<Domain> page(@Param("id") Long id,
                         @Param("name") String name,
                         @Param("tenantId") String tenantId,
                         Pageable pageable);

}
