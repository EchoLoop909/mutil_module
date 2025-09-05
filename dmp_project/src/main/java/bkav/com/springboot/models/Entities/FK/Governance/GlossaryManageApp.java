package bkav.com.springboot.models.Entities.FK.Governance;

import bkav.com.springboot.models.Entities.Apps;
import bkav.com.springboot.models.Entities.GlossaryManage;
import bkav.com.springboot.models.Entities.WorkspaceManage;
import lombok.*;

import javax.persistence.*;
import java.io.Serializable;




@Entity
@Table(name = "gvn_glossary_manage_app",
        uniqueConstraints = @UniqueConstraint(name="uk_wm_app", columnNames={"glossary_manage_id","app_id"}),
        indexes = { @Index(name="idx_wm_app_wm", columnList="glossary_manage_id"),
                @Index(name="idx_wm_app_app", columnList="app_id") })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"glossaryManage","app","tenant"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class GlossaryManageApp implements Serializable {


    @Id
    @Column(
            name = "id",
            updatable = false,
            nullable = false,
            columnDefinition = "CHAR(36) DEFAULT (UUID())"
    )
    private String id;



    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="glossary_manage_id", nullable=false)
    private GlossaryManage glossaryManage;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="app_id", nullable=false)
    private Apps app;
}