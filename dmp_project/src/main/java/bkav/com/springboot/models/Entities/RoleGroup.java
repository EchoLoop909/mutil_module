package bkav.com.springboot.models.Entities;

import bkav.com.springboot.tenant.TenantContextHolder;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.*;

@Entity
@Table(name = "rolegroup", uniqueConstraints = {
        @UniqueConstraint(columnNames = "Name")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@FilterDef(name = "tenantFilter", parameters = @ParamDef(name = "tenantId", type = "string"))
@Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")

public class RoleGroup implements Serializable {


    private static final long serialVersionUID = 1L;


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Long id;

    @JsonIgnore
    @Column(name = "CreateBy")
    private String createdBy;

    @JsonIgnore
    @Column(name = "UpdateBy")
    private String updatedBy;

    @JsonIgnore
    @Column(name = "CreateTime")
    private Date createTime;

    @JsonIgnore
    @Column(name = "UpdateTime")
    private Date updateTime;

    @NotBlank
    @Column(name = "Name", length = 20)
    private String name;

    @Column(name = "Description")
    @Size(max = 255)
    private String description;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "rolegrouppermission",
            joinColumns = @JoinColumn(name = "RoleId"),
            inverseJoinColumns = @JoinColumn(name = "PermissionId"))
    private List<Permission> permissions = new ArrayList<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "userrolegroup",
            joinColumns = @JoinColumn(name = "RoleId"),
            inverseJoinColumns = @JoinColumn(name = "UserId"))
    private List<User> users = new ArrayList<>();

    @Column(name = "Status")
    private boolean status;

    @Column(name = "IsDelete")
    private boolean delete;

    @ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "tenant_id", referencedColumnName = "tenant_id")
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
