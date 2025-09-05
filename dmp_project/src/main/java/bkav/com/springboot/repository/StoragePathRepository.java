package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.StoragePath;
import bkav.com.springboot.models.Entities.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import javax.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

@Repository
public interface StoragePathRepository extends JpaRepository<StoragePath, String> {
    Optional<StoragePath> findByPathAndTenant(String path, Tenant tenant);

    List<StoragePath> findByTenant(Tenant tenant);

    Optional<StoragePath> findByTenantAndIsRootTrue(Tenant tenant);

    boolean existsByParent(StoragePath parent);

    List<StoragePath> findByTenantAndPathStartingWith(Tenant tenant, String path);

    Optional<StoragePath> findById(String id);

    @Query(
            value = "SELECT * FROM bl_storage_path WHERE parent_id = :id AND tenant_id = :tenantId",
            nativeQuery = true
    )
    List<StoragePath> findByStoragePath(@Param("id") String id, @Param("tenantId") String tenantId);


    Optional<StoragePath> findByPath(String path);

    @Query("select s from StoragePath s where s.path = :prefix or s.path like concat(:prefix, '/%')")
    List<StoragePath> findAllByPathWithPrefix(@Param("prefix") String prefix);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from StoragePath s where s.path = :prefix or s.path like concat(:prefix, '/%')")
    List<StoragePath> findAllByPathWithPrefixForUpdate(@Param("prefix") String prefix);


}
