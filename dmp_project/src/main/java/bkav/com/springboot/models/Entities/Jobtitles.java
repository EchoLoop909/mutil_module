package bkav.com.springboot.models.Entities;

import bkav.com.springboot.tenant.TenantContextHolder;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;


@Entity
@Getter
@Setter
@Table(name = "jobtitles", uniqueConstraints = {
        @UniqueConstraint(columnNames = "JobTitlesName")

})

public class Jobtitles implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "JobTitlesId")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long jobTitlesId;

    @Column(name = "TitleIdHRM")
    private String titleIdHRM;

    @Column(name = "status")
    private Integer status;

    @Column(name = "PriorityLevel")
    private Integer priorityLevel;

    @Column(name = "CanGetDocumentCome")
    private boolean canGetDocumentCome;

    @Column(name = "IsClerical")
    private boolean isClerical;

    @Column(name = "JobTitlesName")
    private String jobTitlesName;

    @Column(name = "IsApproved")
    private boolean isApproved;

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


//    @JsonIgnore
//    @OneToOne(mappedBy = "jobtitleId" )
//    private UserDepartmentPosition userDepartmentPosition;

//    @JsonIgnore
//    @ManyToMany(mappedBy = "UsersJobtitle")
//    private List<User> j_user;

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
