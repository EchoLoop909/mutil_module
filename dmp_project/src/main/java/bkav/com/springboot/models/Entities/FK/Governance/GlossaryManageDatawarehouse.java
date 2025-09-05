package bkav.com.springboot.models.Entities.FK.Governance;

import bkav.com.springboot.models.Entities.Datawarehouse;
import bkav.com.springboot.models.Entities.GlossaryManage;
import lombok.*;

import javax.persistence.*;
import java.io.Serializable;



@Entity
@Table(name = "gvn_glossary_manage_datawarehouse",
        uniqueConstraints = @UniqueConstraint(name = "uk_wm_dw", columnNames = {"glossary_manage_id","datawarehouse_id"}),
        indexes = {
                @Index(name = "idx_wm_dw_wm", columnList = "glossary_manage_id"),
                @Index(name = "idx_wm_dw_dw", columnList = "datawarehouse_id")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"glossaryManage","datawarehouse","tenant"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class GlossaryManageDatawarehouse implements Serializable {

    @Id
    @Column(
            name = "id",
            updatable = false,
            nullable = false,
            columnDefinition = "CHAR(36) DEFAULT (UUID())"
    )
    private String id;




    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "glossary_manage_id", nullable = false)
    private GlossaryManage glossaryManage;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "datawarehouse_id", nullable = false)
    private Datawarehouse datawarehouse;


}
