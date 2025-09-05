package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.Glossary;
import bkav.com.springboot.models.Entities.Tag;
import bkav.com.springboot.models.Entities.Workspace;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GlossaryRepository extends JpaRepository<Glossary, Long> {

    // Repo:
    @EntityGraph(attributePaths = "glossaryManage")
    @Query("SELECT g FROM Glossary g " +
            "WHERE (:name IS NULL OR TRIM(:name) = '' " +
            "       OR LOWER(g.name) LIKE LOWER(CONCAT('%', :name, '%'))) " +
            "  AND (:tenantId IS NULL OR g.tenant.id = :tenantId)") // đổi theo mapping thật
    List<Glossary> findGlossary(@Param("name") String name,
                                @Param("tenantId") String tenantId);







}