package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.DataFactory;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface DataDactoryRepository extends JpaRepository<DataFactory, String> {

    @Query(value = "SELECT * FROM datafactory " +
            "WHERE 1=1 " +
            "AND (:keyword IS NULL " +
            "    OR LOWER(description) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "    OR LOWER(type) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "    OR LOWER(name) LIKE LOWER(CONCAT('%', :keyword, '%')))" +
            "AND (:factoryType IS NULL OR type = :factoryType)",
            countQuery = "SELECT count(*) FROM datafactory " +
                    "WHERE 1=1 " +
                    "AND (:keyword IS NULL " +
                    "    OR LOWER(description) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
                    "    OR LOWER(type) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
                    "    OR LOWER(name) LIKE LOWER(CONCAT('%', :keyword, '%')))" +
                    "AND (:factoryType IS NULL OR type = :factoryType)",
            nativeQuery = true)
    Page<DataFactory> searchByKeywordAndFactoryType(@Param("keyword") String keyword,
                                                    @Param("factoryType") String factoryType,
                                                    Pageable pageable);

    DataFactory findByName(String name);

    DataFactory findByIdAlias(String id);


}
