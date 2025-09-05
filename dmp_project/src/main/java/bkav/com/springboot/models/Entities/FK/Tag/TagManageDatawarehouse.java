package bkav.com.springboot.models.Entities.FK.Tag;

import bkav.com.springboot.models.Entities.Datawarehouse;
import bkav.com.springboot.models.Entities.TagManage;
import lombok.*;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(
        name = "gvn_tag_manage_datawarehouse",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_wm_datawarehouse",
                columnNames = {"tag_manage_id", "datawarehouse_id"}
        ),
        indexes = {
                @Index(name = "idx_wm_datawarehouse_wm", columnList = "tag_manage_id"),
                @Index(name = "idx_wm_datawarehouse_dw", columnList = "datawarehouse_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"tagManage", "datawarehouse"})
public class TagManageDatawarehouse implements Serializable {

    @Id
    @Column(
            name = "id",
            updatable = false,
            nullable = false,
            columnDefinition = "CHAR(36) DEFAULT (UUID())"
    )
    private String id;

    // Liên kết với bảng TagManage (Nhiều Datawarehouse thuộc 1 TagManage)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tag_manage_id", nullable = false)
    private TagManage tagManage;

    // Liên kết với bảng Datawarehouse
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "datawarehouse_id", nullable = false)
    private Datawarehouse datawarehouse;
}
