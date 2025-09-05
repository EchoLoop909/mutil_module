package bkav.com.springboot.models.Entities.FK.Domain;

import bkav.com.springboot.models.Entities.DataSource.DataSourceInte;
import bkav.com.springboot.models.Entities.DomainManage;
import lombok.*;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "gvn_domain_manage_datasourceinte",
        uniqueConstraints = @UniqueConstraint(name="uk_dm_dsi", columnNames={"domain_manage_id","datasourceinte_id"}),
        indexes = {
                @Index(name="idx_dm_dsi_dm", columnList="domain_manage_id"),
                @Index(name="idx_dm_dsi_dsi", columnList="datasourceinte_id")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"domainManage", "dataSourceInte"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class DomainManageDataSourceInte implements Serializable {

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
    @JoinColumn(name="datasourceinte_id", nullable=false)
    private DataSourceInte dataSourceInte;
}
