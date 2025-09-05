package bkav.com.springboot.models.Entities.FK.Governance;


import bkav.com.springboot.models.Entities.DataFactory;
import bkav.com.springboot.models.Entities.Tenant;
import bkav.com.springboot.models.Entities.WorkspaceManage;
import lombok.*;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.UUID;

@Entity
@Table(name = "gvn_workspace_manage_datafactory",
        uniqueConstraints = @UniqueConstraint(name="uk_wm_df", columnNames={"workspace_manage_id","datafactory_id"}),
        indexes = { @Index(name="idx_wm_df_wm", columnList="workspace_manage_id"),
                @Index(name="idx_wm_df_df", columnList="datafactory_id") })
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
@ToString(exclude = {"workspaceManage","dataFactory","tenant"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class WorkspaceManageDataFactory implements Serializable {

    @Id
    @Column(
            name = "id",
            updatable = false,
            nullable = false,
            columnDefinition = "CHAR(36) DEFAULT (UUID())"
    )
    private String id;



    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="workspace_manage_id", nullable=false)
    private WorkspaceManage workspaceManage;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name="datafactory_id", nullable=false)
    private DataFactory dataFactory;


}
