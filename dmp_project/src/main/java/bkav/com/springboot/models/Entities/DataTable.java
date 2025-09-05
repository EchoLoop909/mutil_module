package bkav.com.springboot.models.Entities;

import bkav.com.springboot.models.Enum.CharacterSet;
import bkav.com.springboot.models.Enum.Collation;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import lombok.Data;
import org.hibernate.annotations.GenericGenerator;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import javax.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Entity
@Data
@Table(name = "datatable",uniqueConstraints = {
        @UniqueConstraint(columnNames = "Id")
})
public class DataTable implements Serializable {

    @Id
    @Column(name = "Id", updatable = false, nullable = false, columnDefinition = "CHAR(36)")
    private String id = UUID.randomUUID().toString();

    @Column(name = "Name")
    private String name;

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

    @Enumerated(EnumType.STRING)
    @Column(name = "CharacterSet")
    private CharacterSet characterSet;

    @Enumerated(EnumType.STRING)
    @Column(name = "Collation")
    private Collation collation;

    @ManyToOne
    @JoinColumn(name = "SchemaId")
    @JsonIgnore
    @JsonBackReference
    private Schema schema;

    @JsonIgnore
    @OneToMany(mappedBy = "table", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private List<DataField> dataFields = new ArrayList<>();
}
