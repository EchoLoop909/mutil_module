package bkav.com.springboot.models.Entities.FK.Tag;

import bkav.com.springboot.models.Entities.Apps;
import bkav.com.springboot.models.Entities.Dashbroards;
import bkav.com.springboot.models.Entities.TagManage;
import lombok.*;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "gvn_tag_manage_dashboard",
        uniqueConstraints = @UniqueConstraint(name="uk_wm_app", columnNames={"tag_manage_id","dashboard_id"}),
        indexes = { @Index(name="idx_wm_dashboard_wm", columnList="tag_manage_id"),
                @Index(name="idx_wm_dashboard_app", columnList="dashboard_id") })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"tagManage","dashboard","tenant"})
public class TagManageDashboard implements Serializable {

    @Id
    @Column(
            name = "id",
            updatable = false,
            nullable = false,
            columnDefinition = "CHAR(36) DEFAULT (UUID())"
    )
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="tag_manage_id", nullable=false)
    private TagManage tagManage;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="dashboard_id", nullable=false)
    private Dashbroards dashbroards;
}
