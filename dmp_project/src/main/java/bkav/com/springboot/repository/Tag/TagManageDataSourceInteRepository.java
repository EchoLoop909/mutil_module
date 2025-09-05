package bkav.com.springboot.repository.Tag;

import bkav.com.springboot.models.Entities.FK.Tag.TagManageDataFactory;
import bkav.com.springboot.models.Entities.FK.Tag.TagManageDataSourceInte;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TagManageDataSourceInteRepository extends JpaRepository<TagManageDataSourceInte, Integer> {
}
