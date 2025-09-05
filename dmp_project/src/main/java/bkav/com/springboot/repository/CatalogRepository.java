package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.Catalog;
import bkav.com.springboot.models.Enum.TypeCatalog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CatalogRepository extends JpaRepository<Catalog, String> {

    Optional<Catalog> findByHostAndPort(String host, String port);

    @Query(value = "SELECT c.UserName FROM catalog c WHERE c.Id = :catalogId", nativeQuery = true)
    String getUsername(@Param("catalogId") String catalogId);

    @Query(value = "SELECT c.Password FROM catalog c WHERE c.Id = :catalogId", nativeQuery = true)
    String getPassword(@Param("catalogId") String catalogId);

}
