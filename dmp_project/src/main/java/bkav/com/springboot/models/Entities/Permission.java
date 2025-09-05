package bkav.com.springboot.models.Entities;

import bkav.com.springboot.tenant.TenantContextHolder;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;
import org.springframework.beans.factory.annotation.Value;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "permissions", uniqueConstraints = {
        @UniqueConstraint(columnNames = "Id")
})
@Data

@FilterDef(name = "tenantFilter", parameters = @ParamDef(name = "tenantId", type = "string"))
@Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")

@AllArgsConstructor
@NoArgsConstructor
public class Permission implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "Id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @Size(max = 255)
    @Column(name = "NameRole")
    private String nameRole;

    @JsonIgnore
    @NotBlank
    @Size(max = 255)
    @Column(name = "ModulePermission")
    private String modulePermission;

    @NotBlank
    @Size(max = 255)
    @Column(name = "NamePermission")
    private String namePermission;

    @Column(name = "CreateTime")
    private Date createTime = new Date();

    @Column(name = "UpdateTime")
    private Date updateTime = new Date();

    @Column(name = "createBy")
    private String createBy;

    @JsonIgnore
    @Column(name = "updateBy")
    private String updateBy;

    @Value("true")
    @Column(name = "Status", columnDefinition = "boolean default true")
    private boolean status;

    @Column(name = "IsDelete", columnDefinition = "boolean default false")
    private boolean delete;

    @JsonIgnore
    @Column(name = "description")
    private String description;

    @JsonIgnore
    @ManyToMany(mappedBy = "permissions")
    private List<RoleGroup> roleGroupList = new ArrayList<>();


    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "tenant_id", referencedColumnName = "tenant_id")
    @JsonIgnore
    private Tenant tenant;

    @Column(name = "target_uri")
    private String targetUri;

    @Column(name = "http_method")
    private String httpMethod;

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
