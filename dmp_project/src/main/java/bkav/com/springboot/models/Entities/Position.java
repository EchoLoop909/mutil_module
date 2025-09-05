package bkav.com.springboot.models.Entities;

import bkav.com.springboot.tenant.TenantContextHolder;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonView;
import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

@Entity
@Data
@Table(name = "position",uniqueConstraints = {
        @UniqueConstraint(columnNames = "code")
})
public class Position implements Serializable {

    private static final long serialVersionUID = 1L;


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @JsonIgnore
    @Column(name = "code")
    private Long code;

    @Column(name = "name")
    private String name;

    @Column(name = "unit_level")
    private Long unit_level;

    @Column(name = "parent_id")
    private Long parent_id;

    @JsonIgnore
    @Column(name = "shortname")
    private String shortname;

    @Column(name = "status")
    private Boolean status;

    @JsonIgnore
    @Column(name = "create_time")
    private Date create_time;

    @JsonIgnore
    @Column(name = "modify_time")
    private Date modify_time = new Date();

    @JsonIgnore
    @Column(name = "createBy")
    private String createBy;

    @JsonIgnore
    @Column(name = "updateBy")
    private String updateBy;

    @Column(name = "level")
    private String level;


    public Position(String name, Long unit_level, Long parent_id, String level) {
        this.name = name;
        this.unit_level = unit_level;
        this.parent_id = parent_id;
        this.level = level;
    }
    public Position() {

    }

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
