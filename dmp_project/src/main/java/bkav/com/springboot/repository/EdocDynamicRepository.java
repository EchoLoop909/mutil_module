package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.EdocDynamicContact;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EdocDynamicRepository extends JpaRepository<EdocDynamicContact, Long> {
    EdocDynamicContact findByDomain (String domain );
    Page<EdocDynamicContact> findAll(Pageable pageable);
}
