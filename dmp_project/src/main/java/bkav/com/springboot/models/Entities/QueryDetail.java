package bkav.com.springboot.models.Entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.UUID;

@Data
@Entity
@Table(name = "`query`", uniqueConstraints = {
        @UniqueConstraint(columnNames = "Id")
})
public class QueryDetail implements Serializable{

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "Id", updatable = false, nullable = false, columnDefinition = "CHAR(36)")
    private String id = UUID.randomUUID().toString().toString();

    @Column(name = "Name")
    private String name;

    @Column(name = "Content")
    private String content;

    @Column(name = "CreateTime", updatable = false)
    @CreatedDate
    private Date createTime;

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
    @JoinColumn(name = "SchemaId")
    @JsonIgnore
    @JsonBackReference
    private Schema schema;
}
