package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.DynamicContact;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface DynamicContactRepository extends JpaRepository<DynamicContact, Long> {
    Page<DynamicContact> findAll(Pageable pageable);

    @Query( value = "SELECT COUNT(*) FROM dynamiccontact",nativeQuery = true )
    Integer count1();

    @Query( value = "SELECT * FROM dynamiccontact where domain like :domain OR domain_new like :domain",nativeQuery = true )
    DynamicContact findByDomainOrDomainNew(@Param("domain") String domain);

    @Query(value = "SELECT * FROM dynamiccontact WHERE domain IN :domains OR domain_new IN :domains", nativeQuery = true)
    List<DynamicContact> findByDomainInOrDomainNewIn(@Param("domains") List<String> domains);

    @Query(value = "SELECT * FROM dynamiccontact WHERE Id = :Id", nativeQuery = true)
    DynamicContact findbyid (@Param("Id") Long Id);

    @Query(value = "SELECT * FROM dynamiccontact where (:domain is null or domain like %:domain%) AND (:active is null or active = :active ) AND (:agency is null or agency = :agency)", nativeQuery = true)
    Page<DynamicContact> findAllByActive (@Param("active") Long active, @Param("domain") String domain, @Param("agency") Boolean agency, Pageable pageable);

    @Query(value = "SELECT * FROM dynamiccontact where (:domain is null or domain like %:domain%) AND active = 2", nativeQuery = true)
    Page<DynamicContact> findAllByActiveNotApproved (Pageable pageable, @Param("domain") String domain);


    @Query(value = "select * from dynamiccontact where year(create_date) = year(now()) and month(create_date) = ?1",nativeQuery = true)
    List<DynamicContact> findByMonth (int month);

    @Query(value = "SELECT * FROM dynamiccontact where (:name is null or name like %:name%) AND (:domain is null or domain = :domain) AND (:domain_new is null or domain_new = :domain_new) AND (:agency is null or agency = :agency) AND active = 1", nativeQuery = true)
    Page<DynamicContact> findByNameAndDomainAndDomain_new (@Param("name") String name, @Param("domain") String domain, @Param("domain_new") String domain_new, @Param("agency") Boolean agency, Pageable pageable);

    @Query(value = "SELECT * FROM dynamiccontact WHERE (:name IS NULL OR name LIKE %:name%) AND active = 3 AND (:domain IS NULL OR domain = :domain OR domain_new = :domain)", nativeQuery = true)
    Page<DynamicContact> findByDomainAndActiveAndName(@Param("name") String name, @Param("domain") String domain, Pageable pageable);

}
