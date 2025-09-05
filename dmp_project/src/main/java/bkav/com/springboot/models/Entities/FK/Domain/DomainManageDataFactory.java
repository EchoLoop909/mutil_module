package bkav.com.springboot.models.Entities.FK.Domain;

import bkav.com.springboot.models.Entities.DataFactory;
import bkav.com.springboot.models.Entities.DomainManage;
import lombok.*;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "gvn_domain_manage_datafactory",
        uniqueConstraints = @UniqueConstraint(name="uk_dm_df", columnNames={"domain_manage_id","datafactory_id"}),
        indexes = {
                @Index(name="idx_dm_df_dm", columnList="domain_manage_id"),
                @Index(name="idx_dm_df_df", columnList="datafactory_id")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"domainManage", "dataFactory"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class DomainManageDataFactory implements Serializable {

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
    @JoinColumn(name="datafactory_id", nullable=false)
    private DataFactory dataFactory;
}
