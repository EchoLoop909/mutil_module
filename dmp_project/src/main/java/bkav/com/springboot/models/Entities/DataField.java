package bkav.com.springboot.models.Entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import org.hibernate.annotations.GenericGenerator;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.UUID;

@Entity
@Data
@Table(name = "datafield",uniqueConstraints = {
        @UniqueConstraint(columnNames = "Id")
})
public class DataField implements Serializable {

    @Id
    @Column(name = "Id", updatable = false, nullable = false, columnDefinition = "CHAR(36)")
    private String id = UUID.randomUUID().toString();

    @Column(name = "Description")
    private String description;

    @Column(name = "Type")
    private String type;

    @Column(name = "Name")
    private String name;

    @Column(name = "IsPrimaryKey")
    private boolean isPrimaryKey;

    @Column(name = "IsUnique")
    private boolean isUnique;

    @Column(name = "IsNotNull")
    private boolean isNotNull;

    @Column(name = "IsAutoIncrement")
    private boolean isAutoIncrement;

    @Column(name = "IsGenerated")
    private boolean isGenerated;

    @Column(name = "IsBinary")
    private boolean isBinary;

    @Column(name = "IsUnsigned")
    private boolean isUnsigned;

    @Column(name = "IsZeroFill")
    private boolean isZeroFill;

    @Column(name = "DefaultValue")
    private String defaultValue;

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

    @ManyToOne
    @JoinColumn(name = "DataTableId")
    @JsonIgnore
    @JsonBackReference
    private DataTable table;
}
