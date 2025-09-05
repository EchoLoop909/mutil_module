package bkav.com.springboot.models.Entities.FK.Governance;

import bkav.com.springboot.models.Entities.DataFactory;
import bkav.com.springboot.models.Entities.GlossaryManage;
import lombok.*;

import javax.persistence.*;
import java.io.Serializable;


@Entity
@Table(name = "gvn_glossary_manage_datafactory",
        uniqueConstraints = @UniqueConstraint(name="uk_wm_df", columnNames={"glossary_manage_id","datafactory_id"}),
        indexes = { @Index(name="idx_wm_df_wm", columnList="glossary_manage_id"),
                @Index(name="idx_wm_df_df", columnList="datafactory_id") })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"glossaryManage","dataFactory","tenant"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class GlossaryManageDataFactory implements Serializable {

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
    @JoinColumn(name="datafactory_id", nullable=false)
    private DataFactory dataFactory;


}
