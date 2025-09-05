package bkav.com.springboot.models.Entities.FK.Tag;

import bkav.com.springboot.models.Entities.DataFactory;  // Import đúng entity DataFactory
import bkav.com.springboot.models.Entities.TagManage;
import lombok.*;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(
        name = "gvn_tag_manage_datafactory",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_wm_datafactory",
                columnNames = {"tag_manage_id", "datafactory_id"}
        ),
        indexes = {
                @Index(name = "idx_wm_datafactory_wm", columnList = "tag_manage_id"),
                @Index(name = "idx_wm_datafactory_df", columnList = "datafactory_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"tagManage", "dataFactory"})
public class TagManageDataFactory implements Serializable {

    @Id
    @Column(
            name = "id",
            updatable = false,
            nullable = false,
            columnDefinition = "CHAR(36) DEFAULT (UUID())"
    )
    private String id;

    // Liên kết với bảng TagManage (Nhiều DataFactory thuộc 1 TagManage)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tag_manage_id", nullable = false)
    private TagManage tagManage;

    // Liên kết với bảng DataFactory
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "datafactory_id", nullable = false)
    private DataFactory dataFactory;
}
