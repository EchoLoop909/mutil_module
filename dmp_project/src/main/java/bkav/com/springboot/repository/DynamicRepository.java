package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.DynamicContact;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DynamicRepository extends JpaRepository<DynamicContact, Long> {
    DynamicContact findByDomain (String domain );
    Page<DynamicContact> findAll(Pageable pageable);
}
