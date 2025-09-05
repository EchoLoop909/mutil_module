package bkav.com.springboot.repository.DataSource;


import bkav.com.springboot.models.Entities.DataSource.DMPDataField;
import bkav.com.springboot.models.Entities.DataSource.DMPDataTable;

import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import javax.transaction.Transactional;
import java.util.List;

public interface DMPDataFieldRepository extends JpaRepository<DMPDataField, Long> {
    @Query(value = "SELECT * FROM gvn_datafield where DataTableId = :id AND tenant_id = :tenantId", nativeQuery = true)
    Page<DMPDataField> findFields (@Param("id") Long id, @Param("tenantId") String tenantId, Pageable pageable);

//    @Query(value = "DELETE FROM gvn_datafield WHERE DataTableId = :id" ,nativeQuery = true)
//    int deleteFieldByTableId(@Param("id") Long id);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM gvn_datafield WHERE DataTableId IN (SELECT id FROM datatable WHERE DataSourceId IN (:dataSourceIds))", nativeQuery = true)
    void deleteByDataSourceIds(@Param("dataSourceIds") List<Long> dataSourceIds);

    @Query(value = "SELECT FieldName FROM gvn_datafield where DataTableId = :id AND tenant_id = :tenantId", nativeQuery = true)
    List<String> getColumnNames(@Param("id") Long id, @Param("tenantId") String tenantId);

    @Query(value = "SELECT FieldName FROM gvn_datafield WHERE DataTableId = :id AND FieldType = 'text' AND tenant_id = :tenantId", nativeQuery = true)
    List<String> getColumnNamesES(@Param("id") Long id, @Param("tenantId") String tenantId);

//    List<DMPDataField> findByTableId(String tableId);

//    String table(DMPDataTable table);

}
