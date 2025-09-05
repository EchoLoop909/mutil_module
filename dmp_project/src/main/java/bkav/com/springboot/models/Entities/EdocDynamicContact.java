package bkav.com.springboot.models.Entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import javax.persistence.*;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;

@Data
@Entity
@Table(name = "edoc_dynamiccontact")
public class EdocDynamicContact implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "Id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Size(max = 255)
    @Column(name = "name")
    private String name;

    @Size(max = 75)
    @Column(name = "in_charge")
    private String inCharge;

    @Size(max = 75)
    @Column(name = "domain")
    private String domain;

    @Column(name = "domain_new")
    private String domainNew;

    @Size(max = 75)
    @Column(name = "email")
    private String email;

    @Size(max = 75)
    @Column(name = "address")
    private String address;

    @Size(max = 75)
    @Column(name = "telephone")
    private String telephone;

    @Size(max = 75)
    @Column(name = "fax")
    private String fax;

    @Size(max = 75)
    @Column(name = "website")
    private String website;

    @Size(max = 75)
    @Column(name = "type")
    private String type;

    @Column(name = "parent")
    private Long parent;

    @Size(max = 75)
    @Column(name = "version")
    private String version;

    @Size(max = 50)
    @Column(name = "token")
    private String token;

    @Column(name = "status")
    private boolean status;

    @Column(name = "agency")
    private boolean agency;

    @Column(name = "create_date")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss.S")
    @Temporal(TemporalType.TIMESTAMP)
    private Date createDate;

    @Column(name = "modified_date")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss.S")
    @Temporal(TemporalType.TIMESTAMP)
    private Date modifiedDate;

    @Column(name = "receive_notify")
    private boolean receiveNotify;

    @Column(name = "send_vpcp")
    private boolean sendToVPCP;

    @Column(name = "is_integrator_center")
    private boolean integratorCenter;

    @Column(name = "is_egov")
    private boolean is_egov;

    @Size(max = 75)
    @Column(name = "contact_egov")
    private String contact_egov;

    @Column(name = "btn_sendmail")
    private boolean btn_sendmail;

    @Column(name = "send_vpcp_new")
    private boolean send_vpcp_new;

    @Size(max = 75)
    @Column(name = "email_received_notify")
    private String email_received_notify;

    @Column(name = "active")
    private Long active;

    @JsonIgnore
    @Column(name = "createBy")
    private String createBy;

    @JsonIgnore
    @Column(name = "updateBy")
    private String updateBy;

    @OneToOne(fetch =  FetchType.EAGER)
    @JoinColumn(name = "user_id", referencedColumnName = "Id")
//    @JsonIgnore
    private User user;

    @ManyToMany
    @JoinTable(name = "department_dynamic",
            joinColumns = @JoinColumn(name = "DynamicID"),
            inverseJoinColumns = @JoinColumn(name = "DepartmentID"))
    @JsonIgnore
    private Set<Departments> departments = new HashSet<Departments>();
}