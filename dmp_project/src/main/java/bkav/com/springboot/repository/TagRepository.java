package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.Tag;
import bkav.com.springboot.models.Entities.Workspace;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {

    @Query("SELECT DISTINCT t FROM Tag t WHERE " +
            "(:id IS NULL OR t.id = :id) " +
            "AND t.tenant.tenantId = :tenantId")
    Page<Tag> findByIDAndNameAndTenant(
            @Param("id") Long id,
            @Param("tenantId") String tenantId,
            Pageable pageable
    );


    @Query("SELECT t FROM Tag t WHERE " +
            "(:name IS NULL OR LOWER(t.name) LIKE LOWER(CONCAT('%', :name, '%'))) " +
            "AND t.tenant.tenantId = :tenantId")
    Page<Tag> findByNameAndTenant(
            @Param("name") String name,
            @Param("tenantId") String tenantId,
            Pageable pageable
    );

    @EntityGraph(attributePaths = "tagManage") // EAGER OneToOne an toàn với paging
    @Query("select t " +
            "from Tag t " +
            "where (:tenantId is null or t.tenant.tenantId = :tenantId) " +
            "  and (:id is null or t.id = :id) " +
            "  and (:name is null or lower(t.name) like lower(concat('%', :name, '%')))")
    Page<Tag> page(@Param("id") Long id,
                         @Param("name") String name,
                         @Param("tenantId") String tenantId,
                         Pageable pageable);

    boolean existsByName(String name);

    boolean existsByNameAndIdNot(String name, Long id);

}
