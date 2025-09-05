package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.Pages;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PageRepository extends JpaRepository<Pages, Long> {

    org.springframework.data.domain.Page<Pages> findAllByDeleteFalseAndNameContaining(String name, Pageable pageable);

    org.springframework.data.domain.Page<Pages> findAllByDeleteFalseAndId(Long id, Pageable pageable);

    org.springframework.data.domain.Page<Pages> findAllByDeleteFalse(Pageable pageable);

    Optional<Pages> findByName(String name);

    @Query(value = "select * from pages where IsDelete = false and Id in (select distinct PageId  from rolegrouppage where RoleId in( select RoleId from userrolegroup where UserId = ?1))", nativeQuery = true)
    List<Pages> getAllPageIdByUserId1(Long userid);

    @Query(value = "select * from pages", nativeQuery = true)
    List<Pages> getALL();

    List<Pages> findAllByDeleteFalse();

    boolean existsById(Long id);
}
