package bkav.com.springboot.models.Entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;

import javax.persistence.*;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "users",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "Username"),
                @UniqueConstraint(columnNames = "Email")
        })
@Getter
@Setter
@FilterDef(name = "tenantFilter", parameters = @ParamDef(name = "tenantId", type = "string"))
@Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Long id;

    @JsonIgnore
    @Column(name = "departmentid")
    private Long departmentid;

    @JsonIgnore
    @Column(name = "positionId")
    private Long positionId;

    @JsonIgnore
    @Column(name = "jobtitleId")
    private Long jobtitleId;

    @Column(name = "CreateBy")
    private String createdBy;

    @Column(name = "UpdateBy")
    private String updatedBy;

    //    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "CreateTime")
    private Date createTime = new Date();

    //    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "UpdateTime")
    private Date updateTime;

    @NotBlank
    @Column(name = "Username")
    private String username;

    @NotBlank
    @Size(min = 6, max = 50)
    @Email
    @Column(name = "Email")
    private String email;

    @JsonIgnore
    @NotBlank
    @Size(min = 6, max = 120)
    @Column(name = "Password")
    private String password;

    @JsonIgnore
    @Column(name = "RememberPassword")
    private int rememberPassword;

    @ManyToMany
    @JoinTable(name = "userrolegroup",
            joinColumns = @JoinColumn(name = "UserId"),
            inverseJoinColumns = @JoinColumn(name = "RoleId"))
    @JsonIgnore
    private Set<RoleGroup> roles = new HashSet<RoleGroup>();

    @ManyToMany
    @JoinTable(name = "user_department",
            joinColumns = @JoinColumn(name = "UserId"),
            inverseJoinColumns = @JoinColumn(name = "DepartmentID"))
    @JsonIgnore
    private Set<Departments> departments = new HashSet<Departments>();


    @Column(name = "Status")
    private boolean status;

    @Column(name = "IsDelete")
    private boolean delete;

    @Column(name = "mobile")
    private String mobile;

    @Column(name = "gender")
    private Boolean gender;

    @Column(name = "code")
    private String code;

    @Column(name = "fullname")
    private String fullname;

    @Column(name = "address")
    private String address;

    @Column(name = "sso")
    private boolean sso;

    @OneToOne
    @JoinColumn(name = "organization_id",referencedColumnName = "Id")
//    @JsonIgnore
    private EdocDynamicContact dynamicContact;
    public User() {
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id")
    @JsonIgnore
    private Tenant tenant;


    public User(String username, String email, String password, String address, String fullname, String code, Boolean gender, String mobile) {
        this.username = username;
        this.email = email;
        this.password = password;
        this.address = address;
        this.fullname = fullname;
        this.code = code;
        this.gender = gender;
        this.mobile = mobile;
    }







}
