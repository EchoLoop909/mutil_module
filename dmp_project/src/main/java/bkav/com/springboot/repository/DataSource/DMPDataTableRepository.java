package bkav.com.springboot.repository.DataSource;

import bkav.com.springboot.models.Entities.DataSource.DMPDataTable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import javax.transaction.Transactional;
import java.util.List;

public interface DMPDataTableRepository extends JpaRepository<DMPDataTable, Long> {

//    @Query(value = "SELECT * FROM gvn_datatable g WHERE DataSourceId = :id AND g.tenant.tenantId = :tenantId", nativeQuery = true)
//    Page<DMPDataTable> findDataTables(@Param("id") Long id, @Param("tenantId") String tenantId, Pageable pageable);

    @Query("SELECT g FROM DMPDataTable g " +
            "WHERE g.data_source.id = :id " +
            "AND g.tenant.tenantId = :tenantId")
    Page<DMPDataTable> findDataTables(@Param("id") Long id,
                                      @Param("tenantId") String tenantId,
                                      Pageable pageable);


    @Query(value = "SELECT TableName FROM gvn_datatable WHERE DataSourceId = :id", nativeQuery = true)
    List<String> listTableName(@Param("id") Long id);

    @Query(value = "SELECT * FROM gvn_datatable WHERE TableName = :name AND DataSourceId = :dataSourceId", nativeQuery = true)
    DMPDataTable getDataTableByName(@Param("name") String name, @Param("dataSourceId") Long dataSourceId);


    @Query(value = "SELECT * FROM gvn_datatable WHERE DataSourceId = :id", nativeQuery = true)
    List<DMPDataTable> listDataTable(@Param("id") Long id);

    @Modifying
    @Transactional
    @Query(value = "DELETE FROM gvn_datatable WHERE DataSourceId = :id", nativeQuery = true)
    void deleteByDataSource(@Param("id") Long id);

    @Query(value = "SELECT id FROM gvn_datatable WHERE DataSourceId = :dataSourceId", nativeQuery = true)
    List<Long> findIdsByDataSourceId(@Param("dataSourceId") Long dataSourceId);

    @Query(value = "CALL searchDataTable(:tableName, :searchKeyword)", nativeQuery = true)
    List<Object[]> searchDataTable(@Param("tableName") String tableName, @Param("searchKeyword") String searchKeyword);

    @Query(value = "SELECT * FROM gvn_datatable WHERE TableName = :name AND DataSourceId = :dataSourceId", nativeQuery = true)
    List<DMPDataTable> findByTableNameAndDataSourceId(@Param("name") String name, @Param("dataSourceId") Long dataSourceId);
}

