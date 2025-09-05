package bkav.com.springboot.models.Entities;
import bkav.com.springboot.models.Entities.FK.Governance.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;

import javax.persistence.*;
import java.io.Serializable;
import java.util.*;

@Entity
@Table(name = "gvn_workspace_manage")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"appLinks","dashboardLinks","dataFactoryLinks","dataSourceLinks","datawarehouseLinks","workspace","tenant"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class WorkspaceManage implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @JsonIgnore
    @OneToMany(mappedBy = "workspaceManage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WorkspaceManageApp> appLinks = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "workspaceManage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WorkspaceManageDashboard> dashboardLinks = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "workspaceManage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WorkspaceManageDataFactory> dataFactoryLinks = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "workspaceManage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WorkspaceManageDataSourceInte> dataSourceLinks = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "workspaceManage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WorkspaceManageDatawarehouse> datawarehouseLinks = new ArrayList<>();

    @JsonIgnore
    @OneToOne(mappedBy = "workspaceManage", fetch = FetchType.LAZY)
    private Workspace workspace;


    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id")
    private Tenant tenant;
}

