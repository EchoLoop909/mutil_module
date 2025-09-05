package bkav.com.springboot.models.Entities;

import bkav.com.springboot.models.Entities.DataSource.DataSourceInte;
import bkav.com.springboot.models.Entities.FK.Domain.*;
import bkav.com.springboot.tenant.TenantContextHolder;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import lombok.*;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;

import javax.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "gvn_domain_manage")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"appLinks", "dashboardLinks", "dataFactoryLinks", "dataSourceLinks", "datawarehouseLinks", "domain", "tenant"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@FilterDef(name = "tenantFilter", parameters = @ParamDef(name = "tenantId", type = "string"))
@Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")
public class DomainManage implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @OneToMany(mappedBy = "domainManage", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<DomainManageApp> appLinks = new ArrayList<>();

    @OneToMany(mappedBy = "domainManage", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<DomainManageDashboard> dashboardLinks = new ArrayList<>();

    @OneToMany(mappedBy = "domainManage", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<DomainManageDataFactory> dataFactoryLinks = new ArrayList<>();

    @OneToMany(mappedBy = "domainManage", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<DomainManageDataSourceInte> dataSourceLinks = new ArrayList<>();

    @OneToMany(mappedBy = "domainManage", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<DomainManageDatawarehouse> datawarehouseLinks = new ArrayList<>();

    @OneToOne(mappedBy = "domainManage", fetch = FetchType.LAZY)
    @JsonBackReference
    private Domain domain;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id")
    @JsonIgnore
    private Tenant tenant;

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
