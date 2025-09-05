package bkav.com.springboot.models.Entities;

import bkav.com.springboot.models.Enum.TypeCatalog;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import org.hibernate.annotations.GenericGenerator;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Data
@Entity
@Table(name = "catalog", uniqueConstraints = {
        @UniqueConstraint(columnNames = "Id")
})
public class Catalog implements Serializable {

    @Id
    @Column(name = "Id", updatable = false, nullable = false, columnDefinition = "CHAR(36)")
    private String id = UUID.randomUUID().toString().toString();

    @Column(name = "Name")
    private String name;

    @Column(name = "UserName")
    private String userName;

    @Column(name = "Host")
    private String host;

    @Column(name = "Port")
    private String port;

    @Column(name = "Password")
    private String password;

    @Column(name = "Description")
    private String description;

    @JsonIgnore
    @Column(name = "CreateTime", updatable = false)
    @CreatedDate
    private Date createTime;

    @JsonIgnore
    @Column(name = "ModifyTime")
    @LastModifiedDate
    private Date modifyTime;

    @JsonIgnore
    @Column(name = "CreateBy", updatable = false)
    @CreatedBy
    private String createBy;

    @JsonIgnore
    @Column(name = "UpdateBy")
    private String updateBy;

    @Column(name = "TypeCatalog")
    @Enumerated(EnumType.STRING)
    private TypeCatalog typeCatalog;

    @JsonIgnore
    @OneToMany(mappedBy = "catalog", cascade = CascadeType.PERSIST)
    private Set<Schema> schemas = new HashSet<>();

}
