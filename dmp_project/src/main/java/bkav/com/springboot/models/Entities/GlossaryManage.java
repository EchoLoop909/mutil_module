package bkav.com.springboot.models.Entities;

import bkav.com.springboot.models.Entities.DataSource.DataSourceInte;
import bkav.com.springboot.models.Entities.FK.Governance.*;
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
import java.util.HashSet;
import java.util.List;
import java.util.Set;


@Entity
@Table(name = "gvn_glossary_manage")
//@FilterDef(name = "tenantFilter", parameters = @ParamDef(name = "tenantId", type = "string"))
//@Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString(exclude = {"appLinks","dashboardLinks","dataFactoryLinks","dataSourceLinks","datawarehouseLinks","glossary","tenant"})
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class GlossaryManage implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @JsonIgnore
    @OneToMany(mappedBy = "glossaryManage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GlossaryManageApp> appLinks = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "glossaryManage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GlossaryMagageDashboard> dashboardLinks = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "glossaryManage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GlossaryManageDataFactory> dataFactoryLinks = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "glossaryManage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GlossaryManageDataSourceInte> dataSourceLinks = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "glossaryManage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<GlossaryManageDatawarehouse> datawarehouseLinks = new ArrayList<>();


    @OneToOne(mappedBy = "glossaryManage", fetch = FetchType.LAZY)
    @JsonIgnore
    private Glossary glossary;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id")
    @JsonIgnore
    private Tenant tenant;
}
