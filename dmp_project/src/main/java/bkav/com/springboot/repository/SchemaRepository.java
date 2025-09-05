package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.Catalog;
import bkav.com.springboot.models.Entities.Schema;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

@Repository
public interface SchemaRepository extends JpaRepository<Schema, String> {

    @Query(value = "SELECT CASE WHEN EXISTS ( " +
            "SELECT 1 FROM dataschemas WHERE CatalogId = :catalogId AND Name = :name " +
            ") THEN 1 ELSE 0 END",
            nativeQuery = true)
    Integer checkIfNameExists(@Param("catalogId") String catalogId,
                              @Param("name") String name);

    boolean existsByCatalog_Id(String catalogId);

    Page<Schema> findByCatalog_Id(String catalogId, Pageable pageable);

    Page<Schema> findByNameContainingAndCatalog_Id(String name, String catalogId, Pageable pageable);

    List<Schema> findByCatalog(Catalog catalog);
    @Query(value = "SELECT s.CatalogId FROM dataschemas s WHERE s.Id = :schemaId", nativeQuery = true)
    String getCatalogId(@Param("schemaId") String schemaId);

    @Query(value = "SELECT s.Name FROM dataschemas s WHERE s.Id = :schemaId", nativeQuery = true)
    String getSchemaName(@Param("schemaId") String schemaId);

}
