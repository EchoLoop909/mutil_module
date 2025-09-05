package bkav.com.springboot.models.Entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.ParamDef;

import javax.persistence.*;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;

@Entity
@Table(name = "gvn_explorer")
@Getter
@Setter
@FilterDef(name = "tenantFilter", parameters = @ParamDef(name = "tenantId", type = "string"))
@Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")
public class Explorer implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Long id;

    @Column(name = "parentId")
    private Long parentId;

    @Column(name = "pathSuffix")
    private String pathSuffix;

    @Column(name = "length")
    private Long length;

    @Column(name = "permission")
    private Long permission;

    @Column(name = "replication")
    private Long replication;

    @Column(name = "type")
    private Long type;

    @Column(name = "path")
    private String path;

    @Column(name = "blockSize")
    private Long blockSize;

    @Column(name = "accessTime")
    private Long accessTime;

    @Column(name = "isRoot")
    private Boolean isRoot;

    @Column(name = "owner")
    private Long owner;

    @Column(name = "ownerType")
    private Long ownerType;

    @Column(name = "isRecyleBin")
    private Boolean isRecyleBin;

    @Column(name = "dateCreated")
    private Date dateCreated;

    @Column(name = "dateModified")
    private Date dateModified;

    @Column(name = "summary")
    private String summary;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id")
    @JsonIgnore
    private Tenant tenant;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tag_id")
    @JsonIgnore
    private Tag tag;

}
