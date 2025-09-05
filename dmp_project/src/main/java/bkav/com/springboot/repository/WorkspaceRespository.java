package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.Workspace;
import bkav.com.springboot.models.Entities.WorkspaceManage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkspaceRespository extends JpaRepository<Workspace, Long> {
    List<Workspace> findAll();

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);

    @Query(value = "SELECT e.* FROM gvn_workspace e " +
            "JOIN tenants t ON e.tenant_id = t.tenant_id " +
            "WHERE (:id IS NULL OR e.id = :id)" +
            " AND (:name IS NULL OR e.name LIKE CONCAT('%', :name, '%'))" +
            " AND (:tenantId IS NULL OR t.tenant_id = :tenantId)",
            nativeQuery = true)
    Page<Workspace> findWorkspace(@Param("id") Long id,
                                    @Param("name") String name,
                                  @Param("tenantId") String tenantId,
                                  Pageable pageable);


    @EntityGraph(attributePaths = "workspaceManage") // EAGER OneToOne an toàn với paging
    @Query("select w " +
            "from Workspace w " +
            "where (:tenantId is null or w.tenant.tenantId = :tenantId) " +
            "  and (:id is null or w.id = :id) " +
            "  and (:name is null or lower(w.name) like lower(concat('%', :name, '%')))")
    Page<Workspace> page(@Param("id") Long id,
                         @Param("name") String name,
                         @Param("tenantId") String tenantId,
                         Pageable pageable);

    @EntityGraph(attributePaths = "workspaceManage") // EAGER OneToOne an toàn với paging
    @Query("select w " +
            "from Workspace w " +
            "where (:tenantId is null or w.tenant.tenantId = :tenantId) " +
            "  and (:id is null or w.id = :id) " )
    Page<Workspace> search(@Param("id") Long id,
                         @Param("tenantId") String tenantId,
                         Pageable pageable);

}
