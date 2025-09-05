package bkav.com.springboot.models.Entities.FK.Domain;

import bkav.com.springboot.models.Entities.Dashbroards;
import bkav.com.springboot.models.Entities.DomainManage;
import lombok.*;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "gvn_domain_manage_dashboard",
        uniqueConstraints = @UniqueConstraint(name="uk_dm_dashboard", columnNames={"domain_manage_id","dashboard_id"}),
        indexes = {
                @Index(name="idx_dm_dashboard_dm", columnList="domain_manage_id"),
                @Index(name="idx_dm_dashboard_db", columnList="dashboard_id")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"domainManage", "dashboard"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class DomainManageDashboard implements Serializable {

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
    @JoinColumn(name="dashboard_id", nullable=false)
    private Dashbroards dashboard;
}
