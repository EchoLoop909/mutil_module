package bkav.com.springboot.repository.DataSource;

import bkav.com.springboot.models.Entities.DataSource.DataSourceInte;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DataSourceInteRepository extends JpaRepository<DataSourceInte, Long> {
    Page<DataSourceInte> findAll(Pageable pageable);

    Optional<DataSourceInte> findByName(String name);

    Page<DataSourceInte> findByNameIsContaining(String name, Pageable pageable);

    Page<DataSourceInte> findAllByName(String name, Pageable pageable);



    @Query(
            value = "SELECT * " +
                    "FROM gvn_data_source_inte " +
                    "WHERE tenant_id = :tenantId " +
                    "AND (:name IS NULL OR Identifier LIKE CONCAT('%', :name, '%'))",
            countQuery = "SELECT COUNT(*) " +
                    "FROM gvn_data_source_inte " +
                    "WHERE tenant_id = :tenantId " +
                    "AND (:name IS NULL OR Identifier LIKE CONCAT('%', :name, '%'))",
            nativeQuery = true
    )
    Page<DataSourceInte> findAllByNameQL(@Param("tenantId") String tenantId,
                                         @Param("name") String name,
                                         Pageable pageable);



    @Query(value =  "SELECT * FROM gvn_data_source_inte " +
                    "where service_id = :service_id " +
                    "AND tenant_id = :tenantId",
            nativeQuery = true)
    Page<DataSourceInte> findByDataServiceId (
            @Param("service_id") Long service_id,
            @Param("tenantId") String tenantId,
            Pageable pageable);

//    @Query(value = "SELECT gvn_data_source_inte.*\n" +
//            "FROM gvn_data_source_inte\n" +
//            "JOIN dataservice_datasource ON gvn_data_source_inte.Id = dataservice_datasource.datasource_id\n" +
//            "WHERE dataservice_datasource.dataservice_id = :service_id", nativeQuery = true)
//    List<DataSourceInte> findByDataServiceId (@Param("service_id") Long service_id);

    @Query(value = "SELECT * FROM gvn_data_source_inte WHERE tenant_id = :tenantId AND url = :url", nativeQuery = true)
    List<DataSourceInte> findAllByUrlandTenant(@Param("tenantId") String tenantId, @Param("url") String url);


    @Query("SELECT d.url FROM DataSourceInte d WHERE d.id = :id")
    String findUrlById(@Param("id") Long id);

    @Query("SELECT d.username FROM DataSourceInte d WHERE d.id = :id")
    String findUsernameById(@Param("id") Long id);

    @Query("SELECT d.password FROM DataSourceInte d WHERE d.id = :id")
    String findPasswordById(@Param("id") Long id);

}

