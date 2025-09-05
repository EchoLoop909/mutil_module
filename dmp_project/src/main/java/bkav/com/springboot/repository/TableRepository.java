package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.DataTable;
import bkav.com.springboot.models.Entities.Schema;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface TableRepository extends JpaRepository<DataTable, String> {

    @Query(value = "SELECT CASE WHEN EXISTS ( " +
            "SELECT 1 FROM datatable WHERE SchemaId = :schemaId AND Name = :name " +
            ") THEN 1 ELSE 0 END",
            nativeQuery = true)
    Integer checkIfNameExists(@Param("schemaId") String schemaId,
                              @Param("name") String name);

    List<DataTable> findBySchema(Schema schema);
}
