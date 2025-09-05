package bkav.com.springboot.models.Entities.DataSource;

import bkav.com.springboot.models.Entities.DomainManage;
import bkav.com.springboot.models.Entities.ExportedDatabaseInfo;
import bkav.com.springboot.models.Entities.FK.Governance.WorkspaceManageDataSourceInte;
import bkav.com.springboot.models.Entities.Tenant;
import bkav.com.springboot.models.Entities.WorkspaceManage;
import bkav.com.springboot.models.Entities.*;
import bkav.com.springboot.models.Enum.DataSourceEngine;
import bkav.com.springboot.tenant.TenantContextHolder;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import javax.persistence.*;
import java.io.Serializable;
import java.util.*;

@Data
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "gvn_data_source_inte", uniqueConstraints = {
        @UniqueConstraint(columnNames = "Id")
})
@JsonIgnoreProperties
@FilterDef(name = "tenantFilter", parameters = @ParamDef(name = "tenantId", type = "string"))
@Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")

@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class DataSourceInte implements Serializable  {
    @Id
    @Column(name = "Id")
    @GeneratedValue
    private Long id;

    @Column(name = "Identifier")
    private String name;


    @Column(name = "Type")
    private int type;
// Hien tai chi la che do rdsmb

    @Column(name = "Engine")
    @Enumerated(EnumType.STRING)
    private DataSourceEngine engine;
    // Sau co the su dung enum

    @Column(name = "DriverClass")
    private String driver;

    @Column(name = "Url")
    private String url;

    @Column(name = "Username")
    private String username;

    @Column(name = "Password")
    private String password;


    @Column(name = "AuthenClass")
    private String authClass;

    @JsonIgnore
    @Column(name = "CreateTime", updatable = false)
    @CreatedDate
    private Date create_time;

    @JsonIgnore
    @Column(name = "ModifyTime")
    @LastModifiedDate
    private Date modify_time;

    @JsonIgnore
    @Column(name = "CreateBy", updatable = false)
    @CreatedBy
    private String createBy;

    @JsonIgnore
    @Column(name = "UpdateBy")
    private String updateBy;

    @Column(name = "ds_type", nullable = false, columnDefinition = "varchar(50) default 'Datasource'")
    private String dataSource_type = "Datasource";



    @OneToMany(mappedBy = "data_source", cascade = CascadeType.ALL)
    private List<DMPDataTable> dataTables = new ArrayList<>();

    @OneToMany(mappedBy = "dataSource", cascade = CascadeType.ALL)
    private List<ExportedDatabaseInfo> exportedDatabaseInfos = new ArrayList<>();


//    @ManyToMany(mappedBy = "dataSourceIntes", fetch = FetchType.LAZY)
//    @JsonIgnore
//    private Set<WorkspaceManage> workspaceManages = new HashSet<>();


    // Join-entity links
    @OneToMany(mappedBy = "dataSourceInte")
    private Set<WorkspaceManageDataSourceInte> workspaceLinks = new HashSet<>();






    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id")
    @JsonIgnore
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "metric_manage_id", referencedColumnName = "id")
    private MetricManage metricManage;



    @PrePersist
    public void assignTenantBeforeInsert() {
        if (this.tenant == null) {
            String tenantId = TenantContextHolder.getTenantId();
            if (tenantId != null) {
                Tenant t = new Tenant();
                t.setTenantId(tenantId); // chỉ cần set ID, Hibernate sẽ hiểu
                this.tenant = t;
            }
        }
    }

}
