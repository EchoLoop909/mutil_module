package bkav.com.springboot.models.Entities;

import bkav.com.springboot.models.Entities.DataSource.DataSourceInte;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;

import javax.persistence.*;
import java.io.Serializable;
import java.util.List;

@Entity
@Table(name = "gvn_metric_manage")
@Data
@FilterDef(name = "tenantFilter", parameters = @ParamDef(name = "tenantId", type = "string"))
@Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")
public class MetricManage implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @OneToMany(mappedBy = "metricManage", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Apps> apps;

    @OneToMany(mappedBy = "metricManage", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Dashbroards> dashbroards;

    @OneToMany(mappedBy = "metricManage", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<DataFactory> dataFactories;

    @OneToMany(mappedBy = "metricManage", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<Datawarehouse> datawarehouses;

    @OneToMany(mappedBy = "metricManage", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private List<DataSourceInte> dataSourceIntes;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "metric_id")
    @JsonIgnore
    private Metric metric;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id")
    @JsonIgnore
    private Tenant tenant;
}
