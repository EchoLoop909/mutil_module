package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.DataField;
import bkav.com.springboot.models.Entities.DataTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DataFieldRepository extends JpaRepository<DataField, String> {
    List<DataField> findByTableId(String tableId);

    String table(DataTable table);

    void deleteByTableId(String tableId);

}
