package bkav.com.springboot.models.Entities.FK.Governance;

import bkav.com.springboot.models.Entities.DataSource.DataSourceInte;
import bkav.com.springboot.models.Entities.GlossaryManage;
import lombok.*;

import javax.persistence.*;
import java.io.Serializable;



@Entity
@Table(name = "gvn_glossary_manage_datasourceinte",
        uniqueConstraints = @UniqueConstraint(
                name="uk_wm_dsi", columnNames={"glossary_manage_id","datasourceinte_id"}),
        indexes = { @Index(name="idx_wm_dsi_wm", columnList="glossary_manage_id"),
                @Index(name="idx_wm_dsi_dsi", columnList="datasourceinte_id") })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"glossaryManage","dataSourceInte","tenant"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class GlossaryManageDataSourceInte implements Serializable {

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
    @JoinColumn(name="datasourceinte_id", nullable=false)
    private DataSourceInte dataSourceInte;


}