package bkav.com.springboot.repository;

import bkav.com.springboot.models.Entities.Tag;
import bkav.com.springboot.models.Entities.TagManage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TagManageRepository extends JpaRepository<TagManage, Long> {
    TagManage findByTag(Tag tag);
}
