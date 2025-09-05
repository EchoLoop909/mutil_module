package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.Glossary;
import bkav.com.springboot.models.Entities.GlossaryManage;
import bkav.com.springboot.models.Entities.Tag;
import bkav.com.springboot.models.Entities.TagManage;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface GlossaryManageRepository extends JpaRepository<GlossaryManage, Long> {

    GlossaryManage findByGlossary(Glossary glossary);

    // Cách 1: dùng native DELETE
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Transactional
    @Query(value = "DELETE FROM gvn_glossary_manage WHERE id = :glossaryMnId", nativeQuery = true)
    int deleteGlossaryManageById(@Param("glossaryMnId") Long glossaryMnId);
}