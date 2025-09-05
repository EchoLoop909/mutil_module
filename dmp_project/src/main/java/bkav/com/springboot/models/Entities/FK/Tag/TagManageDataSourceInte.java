package bkav.com.springboot.models.Entities.FK.Tag;

import bkav.com.springboot.models.Entities.DataSource.DataSourceInte;
import bkav.com.springboot.models.Entities.TagManage;
import lombok.*;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(
        name = "gvn_tag_manage_datasource_inte",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_wm_datasource_inte",
                columnNames = {"tag_manage_id", "datasource_inte_id"}
        ),
        indexes = {
                @Index(name = "idx_wm_datasource_wm", columnList = "tag_manage_id"),
                @Index(name = "idx_wm_datasource_df", columnList = "datasource_inte_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"tagManage", "dataSourceInte"})
public class TagManageDataSourceInte implements Serializable {

    @Id
    @Column(
            name = "id",
            updatable = false,
            nullable = false,
            columnDefinition = "CHAR(36) DEFAULT (UUID())"
    )
    private String id;

    // Liên kết với bảng TagManage (Nhiều DataSourceInte thuộc 1 TagManage)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tag_manage_id", nullable = false)
    private TagManage tagManage;

    // Liên kết với bảng DataSourceInte
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "datasource_inte_id", nullable = false)
    private DataSourceInte dataSourceInte;
}
