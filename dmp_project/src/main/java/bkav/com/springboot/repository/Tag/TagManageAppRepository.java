package bkav.com.springboot.repository.Tag;

import bkav.com.springboot.models.Entities.FK.Tag.TagManageApp;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TagManageAppRepository extends JpaRepository<TagManageApp, Long> {
}
