package bkav.com.springboot.models.Entities;

import bkav.com.springboot.models.Entities.FK.Governance.WorkspaceManageDataFactory;
import bkav.com.springboot.models.Enum.FactoryStatus;
import bkav.com.springboot.models.Enum.FactoryType;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.EqualsAndHashCode;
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
@Table(name = "datafactory", uniqueConstraints = {
        @UniqueConstraint(columnNames = "Id")
})

@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class DataFactory implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @Column(name = "Id", updatable = false, nullable = false, columnDefinition = "CHAR(36)")
    private String id = UUID.randomUUID().toString();

    @Column(name = "Name")
    private String name;

    @Column(name = "Description")
    private String description;

    @Column(name = "IdAlias")
    private String idAlias;

    @Column(name = "Status")
    @Enumerated(EnumType.STRING)
    private FactoryStatus factoryStatus;

    @Column(name = "Type")
    @Enumerated(EnumType.STRING)
    private FactoryType factoryType;

    @Column(name = "Queued")
    private String queued;

    @Column(name = "`Read`")
    private String read;

    @Column(name = "`Write`")
    private String write;

    @JsonIgnore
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

    @Column(name = "type", nullable = false, columnDefinition = "varchar(50) default 'DataFactory'")
    private String type = "DataFactory";

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "metric_manage_id", referencedColumnName = "id")
    private MetricManage metricManage;

    @JsonIgnore
    @OneToMany(mappedBy = "dataFactory")
    private Set<WorkspaceManageDataFactory> workspaceLinks = new HashSet<>();





}
