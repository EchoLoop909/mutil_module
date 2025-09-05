package bkav.com.springboot.models.Entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.ParamDef;

import javax.persistence.*;
import java.io.Serializable;
import java.util.Date;
import java.util.UUID;

@Entity
@Table(name = "bl_storage_path")
@Data
@FilterDef(name = "tenantFilter", parameters = @ParamDef(name = "tenantId", type = "string"))
@Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")
public class StoragePath implements Serializable {

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "Id", updatable = false, nullable = false, columnDefinition = "VARCHAR(36)")
    private String Id;



    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id") // Liên kết đến chính bảng Identifier
    private StoragePath parent;

    @Column(name = "PathSuffix", nullable = false, length = 300)
    private String pathSuffix;

    @Column(name = "Length")
    private Double length;

    @Column(name = "Permission")
    private Integer permission;

    @Column(name = "Replication")
    private Integer replication;

    @Column(name = "Type")
    private Byte type;

    @Lob
    @Column(name = "Path", nullable = false, columnDefinition = "TEXT")
    private String path;

    @Column(name = "BlockSize")
    private Integer blockSize;

    @Column(name = "AccessTime")
    private Integer accessTime;

    @Column(name = "IsRoot", nullable = false)
    private Boolean isRoot;

    @Column(name = "Owner", nullable = false)
    private Integer owner;

    @Column(name = "OwnerType", nullable = false)
    private Integer ownerType;

    @Column(name = "IsRecyleBin")
    private Boolean isRecyleBin;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "DateCreated", nullable = false)
    private Date dateCreated;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "DateModified", nullable = false)
    private Date dateModified;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id")
    @JsonIgnore
    private Tenant tenant;
}
