package bkav.com.springboot.models.Entities.FK.Governance;

import bkav.com.springboot.models.Entities.Dashbroards;
import bkav.com.springboot.models.Entities.GlossaryManage;
import lombok.*;

import javax.persistence.*;
import java.io.Serializable;




@Entity
@Table(name = "gvn_glossary_manage_dashboard",
        uniqueConstraints = @UniqueConstraint(name="uk_wm_dashboard", columnNames={"glossary_manage_id","dashboard_id"}),
        indexes = { @Index(name="idx_wm_dboard_wm", columnList="glossary_manage_id"),
                @Index(name="idx_wm_dboard_db", columnList="dashboard_id") })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"glossaryManage","dashboard","tenant"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class GlossaryMagageDashboard implements Serializable {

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
    @JoinColumn(name="dashboard_id", nullable=false)
    private Dashbroards dashboard;


}
