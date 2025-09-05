package bkav.com.springboot.models.Entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.Filters;
import org.hibernate.annotations.ParamDef;

import javax.persistence.*;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
@Data
@Entity
@Table(name = "department", uniqueConstraints = {
        @UniqueConstraint(columnNames = "code")})

@FilterDef(name = "tenantFilter", parameters = @ParamDef(name = "tenantId", type = "string"))
@Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")
public class Departments implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code")
    private String code;

    @Column(name = "domain")
    private String domain;

    @Column(name = "name")
    private String name;

    @Column(name = "unit_level")
    private Long unit_Level;

    @Column(name = "parent_id")
    private Long parent_Id;

    @Size(max = 100)
    @Column(name = "departmentextid")
    private String departmenTextId;

    @Size(max = 250)
    @Column(name = "departmentpath")
    private String departmentPath;

    @Size(max = 100)
    @Column(name = "shortname")
    private String shortName;

    @Column(name = "status")
    private Boolean status;

    @JsonIgnore
    @Column(name = "create_time")
    private Date create_Time;

    @JsonIgnore
    @Column(name = "modify_time")
    private Date modify_Time = new Date();

    @JsonIgnore
    @Column(name = "createBy")
    private String createBy;

    @JsonIgnore
    @Column(name = "updateBy")
    private String updateBy;

    @Size(max = 5)
    @Column(name = "level")
    private String level;

    @Size(max = 20)
    @Column(name = "DicstrinstCode")
    private String dicstrinstCode;

    @Size(max = 250)
    @Column(name = "ObjectGuid")
    private String objectGuid;

    @Size(max = 20)
    @Column(name = "UserManager")
    private String userManager;

    @Size(max = 100)
    @Column(name = "ProvinceCode")
    private String provinceCode;

    @Column(name = "IsDelete")
    private Boolean isDelete;

    @Size(max = 250)
    @Column(name = "DeptFullName")
    private String deptFullName;

    @Column(name = "DeptFullNameParent")
    private String deptFullNameParent;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "user_department",
            joinColumns = @JoinColumn(name = "DepartmentID"),
            inverseJoinColumns = @JoinColumn(name = "UserId"))
    @JsonIgnore
    private List<User> users = new ArrayList<>();

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "department_dynamic",
            joinColumns = @JoinColumn(name = "DepartmentID"),
            inverseJoinColumns = @JoinColumn(name = "DynamicID"))
    @JsonIgnore
    private List<EdocDynamicContact> dynamic = new ArrayList<>();


    // ✅ GIỮ LẠI QUAN HỆ ManyToOne (nếu bạn cần lấy tenant info)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", referencedColumnName = "tenant_id")
    @JsonIgnore
    private Tenant tenant;





}
