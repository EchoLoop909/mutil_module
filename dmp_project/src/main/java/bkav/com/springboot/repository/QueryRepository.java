package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.QueryDetail;
import bkav.com.springboot.models.Entities.Schema;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QueryRepository extends JpaRepository<QueryDetail, String> {

    List<QueryDetail> findBySchema(Schema schema);

    boolean existsBySchemaAndName(Schema schema, String name);
}
