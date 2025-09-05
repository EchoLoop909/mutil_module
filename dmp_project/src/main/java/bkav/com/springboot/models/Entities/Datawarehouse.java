package bkav.com.springboot.models.Entities;

import bkav.com.springboot.models.Entities.FK.Governance.WorkspaceManageDataFactory;
import bkav.com.springboot.models.Entities.FK.Governance.WorkspaceManageDatawarehouse;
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
@Table(name = "gvn_data_warehouses")
@Data
@FilterDef(name = "tenantFilter", parameters = @ParamDef(name = "tenantId", type = "string"))
@Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")

@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Datawarehouse implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Long id;

    @Column(name = "name")
    private String name;

    @Column(name = "decscreption")
    private String decscreption;

    @Column(name = "dateCreated")
    private Date dateCreated;

    @Column(name = "dateModified")
    private Date dateModified;

    @Column(name = "type", nullable = false, columnDefinition = "varchar(50) default 'Warehouse'")
    private String type = "Warehouse";


    @JsonIgnore
    @OneToMany(mappedBy = "datawarehouse", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<WorkspaceManageDatawarehouse> workspaceLinks = new HashSet<>();







    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id")
    @JsonIgnore
    private Tenant tenant;




    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "metric_manage_id", referencedColumnName = "id")
    private MetricManage metricManage;

}
