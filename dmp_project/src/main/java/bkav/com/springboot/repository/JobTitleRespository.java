package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.Jobtitles;


import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface JobTitleRespository extends JpaRepository<Jobtitles, Long> {

    boolean existsById(Long id);

    @Query(value = "SELECT * FROM jobtitles " +
            "WHERE tenant_id = :tenantId " +
            "AND JobTitlesName = :name",
            nativeQuery = true)
    Jobtitles findByName(@Param("tenantId") String tenantId,
                         @Param("name") String name);


    @Query(value = "SELECT * FROM jobtitles " +
            "WHERE tenant_id = :tenantId " +
            "AND (:JobTitlesName IS NULL OR JobTitlesName LIKE CONCAT('%', :JobTitlesName, '%')) " +
            "AND (:JobTitlesId IS NULL OR JobTitlesId = :JobTitlesId)",
            nativeQuery = true)
    Page<Jobtitles> findJobtitles(@Param("tenantId") String tenantId,
                                  @Param("JobTitlesId") Long JobTitlesId,
                                  @Param("JobTitlesName") String JobTitlesName,
                                  Pageable pageable);

}

