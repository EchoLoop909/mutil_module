package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.Domain;
import bkav.com.springboot.models.Entities.DomainManage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface DomainManageRepository extends JpaRepository<DomainManage, String> {
    DomainManage findByDomain(Domain domain);

    // Cách 1: dùng native DELETE
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query(value = "DELETE FROM gvn_domain_manage WHERE id = :domainnId", nativeQuery = true)
    int deleteDomainManageById(@Param("domainnId") Long domainnId);
}
