package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.ExportedDatabaseInfo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ExportedDatabaseInfoRepository extends JpaRepository<ExportedDatabaseInfo, Long> {

    @Query("SELECT e FROM ExportedDatabaseInfo e " +
            "JOIN e.dataSource ds " +
            "WHERE (:dataSourceId IS NULL OR e.dataSourceId = :dataSourceId) " +
//            "AND (:databaseTypeName IS NULL OR LOWER(e.databaseTypeName) LIKE LOWER(CONCAT('%', :databaseTypeName, '%'))) " +
            "AND (:tenantId IS NULL OR ds.tenant.tenantId = :tenantId)")
    Page<ExportedDatabaseInfo> findExportedInfo(
            @Param("dataSourceId") Long dataSourceId,
//            @Param("databaseTypeName") String databaseTypeName,
            @Param("tenantId") String tenantId,
            Pageable pageable
    );



}
