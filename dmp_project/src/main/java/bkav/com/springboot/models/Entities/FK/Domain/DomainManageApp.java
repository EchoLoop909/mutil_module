package bkav.com.springboot.models.Entities.FK.Domain;

import bkav.com.springboot.models.Entities.Apps;
import bkav.com.springboot.models.Entities.DomainManage;
import bkav.com.springboot.models.Entities.WorkspaceManage;
import lombok.*;

import javax.persistence.*;
import java.io.Serializable;

@Entity
@Table(name = "gvn_domain_manage_app",
        uniqueConstraints = @UniqueConstraint(name="uk_dm_app", columnNames={"domain_manage_id","app_id"}),
        indexes = {
                @Index(name="idx_dm_app_dm", columnList="domain_manage_id"),
                @Index(name="idx_dm_app_app", columnList="app_id")
        })
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"domainManage", "app"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class DomainManageApp implements Serializable {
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
    @JoinColumn(name="app_id", nullable=false)
    private Apps app;
}
