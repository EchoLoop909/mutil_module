package bkav.com.springboot.models.Entities.DataSource;

import bkav.com.springboot.models.Entities.Tenant;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;

import javax.persistence.*;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Data
@Getter
@Setter
@Table(name = "gvn_datatable",uniqueConstraints = {
        @UniqueConstraint(columnNames = "Id")
})
@FilterDef(name = "tenantFilter", parameters = @ParamDef(name = "tenantId", type = "string"))
@Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")
public class DMPDataTable implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Long dataTableID;

    @Size(max = 200)
    @Column(name = "TableName")
    private String tableName;

    @Size(max = 200)
    @Column(name = "Description")
    private String description;

    @Column(name = "IsActivated")
    private boolean isActivated;

    @Column(name = "IsDelete")
    private Long isDelete;

    @JsonIgnore
    @Column(name = "Created_date")
    private Date createdDate;

    @JsonIgnore
    @Column(name = "Modified_date")
    private Date modifiedDate;

    @JsonIgnore
    @Column(name = "Created_by")
    private String createBy;

    @JsonIgnore
    @Column(name = "Modified_by")
    private String updateBy;

    @ManyToOne
    @JoinColumn(name = "DataSourceId")
    @JsonIgnore
    private DataSourceInte data_source;

    @JsonIgnore
    @OneToMany(mappedBy = "data_table", cascade = CascadeType.ALL)
    private List<DMPDataField> dataFields = new ArrayList<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "tenant_id", referencedColumnName = "tenant_id")
    @JsonIgnore
    private Tenant tenant;
}
