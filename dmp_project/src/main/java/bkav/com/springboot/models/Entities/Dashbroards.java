package bkav.com.springboot.models.Entities;

import bkav.com.springboot.models.Entities.FK.Governance.WorkspaceManageDashboard;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

@Entity
@Data
@Table(name = "gvn_dashbroards")
@FilterDef(name = "tenantFilter", parameters = @ParamDef(name = "tenantId", type = "string"))
@Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Dashbroards implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Long id;

    @Column(name = "name")
    private String name;

    @Column(name = "status")
    private String status;

    @Column(name = "tags")
    private String tags;

    @Column(name = "dashboardPageId")
    private String dashboardPageId;

    @Column(name = "dateCreate")
    private Date dateCreate;

    @Column(name = "dateMotified")
    private Date dateMotified;

    @Column(name = "departmentId")
    private String departmentId;

    @Column(name = "description")
    private String description;

    @Column(name = "hasfrientUrl")
    private Boolean hasfrientUrl;

    @Column(name = "infographic")
    private Boolean infographic;

    @Column(name = "type", nullable = false, columnDefinition = "varchar(50) default 'Dashboard'")
    private String type = "Dashboard";


    @JsonIgnore
    @OneToMany(mappedBy = "dashboard")
    private Set<WorkspaceManageDashboard> workspaceLinks = new HashSet<>();

//    @ManyToOne
//    @JoinColumn(name = "domain_manage_id")
//    @JsonBackReference
//    private DomainManage domainManage;





    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "metric_manage_id", referencedColumnName = "id")
    private MetricManage metricManage;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id")
    @JsonIgnore
    private Tenant tenant;
}
