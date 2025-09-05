package bkav.com.springboot.models.Entities.FK.Domain;

import bkav.com.springboot.models.Entities.Datawarehouse;
import bkav.com.springboot.models.Entities.DomainManage;
import lombok.*;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "gvn_domain_manage_datawarehouse",
        uniqueConstraints = @UniqueConstraint(name="uk_dm_dw", columnNames={"domain_manage_id","datawarehouse_id"}),
        indexes = {
                @Index(name="idx_dm_dw_dm", columnList="domain_manage_id"),
                @Index(name="idx_dm_dw_dw", columnList="datawarehouse_id")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"domainManage", "datawarehouse"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class DomainManageDatawarehouse implements Serializable {

    @Id
    @Column(
            name = "id",
            updatable = false,
            nullable = false,
            columnDefinition = "CHAR(36) DEFAULT (UUID())"
    )
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="domain_manage_id", nullable=false)
    private DomainManage domainManage;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="datawarehouse_id", nullable=false)
    private Datawarehouse datawarehouse;
}
