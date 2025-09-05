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
import java.util.Date;

@Data
@Getter
@Setter
@Entity
@Table(name = "gvn_datafield",uniqueConstraints = {
        @UniqueConstraint(columnNames = "Id")
})
@FilterDef(name = "tenantFilter", parameters = @ParamDef(name = "tenantId", type = "string"))
@Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")

public class DMPDataField implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Long dataFieldId;

    @JsonIgnore
    @Size(max = 255)
    @Column(name = "Description")
    private String description;

    @Size(max = 45)
    @Column(name = "FieldType")
    private String fieldType;

    @Size(max = 255)
    @Column(name = "FieldName")
    private String fieldName;

    @Column(name = "IsActivated")
    private boolean IsActivated;

    @Size(max = 255)
    @Column(name = "Alias")
    private String alias;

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
    @JoinColumn(name = "DataTableId")
    @JsonIgnore
    private  DMPDataTable data_table;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "tenant_id", referencedColumnName = "tenant_id")
    @JsonIgnore
    private Tenant tenant;

}
