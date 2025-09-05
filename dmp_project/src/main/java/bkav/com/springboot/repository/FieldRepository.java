package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.DataField;
import bkav.com.springboot.models.Entities.DataTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FieldRepository extends JpaRepository<DataField, Long> {

    List<DataField> findByTable (DataTable table);
}
