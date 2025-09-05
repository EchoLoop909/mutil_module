package bkav.com.springboot.models.Entities;

import bkav.com.springboot.models.Entities.DataSource.DataSourceInte;
import bkav.com.springboot.models.Entities.FK.Governance.*;
import bkav.com.springboot.models.Entities.FK.Tag.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;

import javax.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "gvn_tag_manage")
@Data
@FilterDef(name = "tenantFilter", parameters = @ParamDef(name = "tenantId", type = "string"))
@Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")
@ToString(exclude = {"appLinks","dashboardLinks","dataFactoryLinks","dataSourceLinks","datawarehouseLinks","workspace","tenant"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
@AllArgsConstructor
public class TagManage implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @JsonIgnore
    @OneToMany(mappedBy = "tagManage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TagManageApp> appLinks = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "tagManage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TagManageDashboard> dashboardLinks = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "tagManage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TagManageDataFactory> dataFactoryLinks = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "tagManage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TagManageDataSourceInte> dataSourceLinks = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "tagManage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TagManageDatawarehouse> datawarehouseLinks = new ArrayList<>();

    @JsonIgnore
    @OneToOne(mappedBy = "tagManage", fetch = FetchType.LAZY)
    private Tag tag;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id")
    private Tenant tenant;
}
