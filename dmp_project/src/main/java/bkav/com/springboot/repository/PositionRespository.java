package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.Jobtitles;
import bkav.com.springboot.models.Entities.Position;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.repository.query.Param;
@Repository
public interface PositionRespository extends JpaRepository<Position, Long> {

    @Query(value = "SELECT * FROM position " +
            "WHERE tenant_id = :tenantId " +
            "AND (:name IS NULL OR name LIKE %:name%) " +
            "AND (:id IS NULL OR id = :id)",
            nativeQuery = true)
    Page<Position> findPositions(@Param("tenantId") String tenantId,
                                 @Param("id") Long id,
                                 @Param("name") String name,
                                 Pageable pageable);


    Boolean existsByCode(Long code);
}
