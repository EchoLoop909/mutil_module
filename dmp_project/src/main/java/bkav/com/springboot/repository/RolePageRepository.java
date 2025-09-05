package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.RoleGroup;
import bkav.com.springboot.models.Entities.RolePage;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface RolePageRepository extends JpaRepository<RolePage, Long> {

    @Query(value = "select * from rolegrouppage where RoleId = 9 and PageId = 1", nativeQuery = true)
    RolePage findRolePageByRoleAndPage();
}
