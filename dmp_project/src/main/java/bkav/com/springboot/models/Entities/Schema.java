package bkav.com.springboot.models.Entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import lombok.Data;
import org.hibernate.annotations.GenericGenerator;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import javax.persistence.*;
import java.util.*;

@Data
@Entity
@Table(name = "dataschemas", uniqueConstraints = {
        @UniqueConstraint(columnNames = "Id")
})
public class Schema {

    @Id
    @Column(name = "Id", updatable = false, nullable = false, columnDefinition = "CHAR(36)")
    private String id = UUID.randomUUID().toString();

    @Column(name = "Name")
    private String name;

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

    @Column(name = "Description")
    private String description;

    @ManyToOne
    @JoinColumn(name = "CatalogId")
    @JsonIgnore
    private Catalog catalog;

    @JsonIgnore
    @OneToMany(mappedBy = "schema", cascade = CascadeType.ALL)
    @JsonManagedReference
    private List<DataTable> tables;
}
