package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.DataTable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DataTableRepository<S extends DataTable> extends JpaRepository<S, String> {
    List<DataTable> findBySchema_Id(String schemaId);
}
