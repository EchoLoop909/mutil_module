    package bkav.com.springboot.models.Entities;

    import bkav.com.springboot.tenant.TenantContextHolder;
    import com.fasterxml.jackson.annotation.JsonIgnore;
    import com.fasterxml.jackson.annotation.JsonManagedReference;
    import lombok.*;
    import org.hibernate.annotations.Filter;
    import org.hibernate.annotations.FilterDef;
    import org.hibernate.annotations.ParamDef;

    import javax.persistence.*;
    import java.io.Serializable;
    import java.util.ArrayList;
    import java.util.Date;
    import java.util.List;


    @Entity
    @Getter
    @Setter
    @Table(name = "gvn_glossary")
    @EqualsAndHashCode(onlyExplicitlyIncluded = true)
    @ToString(onlyExplicitlyIncluded = true)
    @FilterDef(name = "tenantFilter", parameters = @ParamDef(name = "tenantId", type = "string"))
    @Filter(name = "tenantFilter", condition = "tenant_id = :tenantId")
    public class Glossary implements Serializable {

        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "id")
        @EqualsAndHashCode.Include
        private Long id;

        @Column(name = "name")
        private String name;

        @Column(name = "description")
        private String description;

        @Column(name = "createDate")
        private Date createDate;

        @Column(name = "updateDate")
        private Date updateDate;

        @Column(name = "nodeId")
        private Integer nodeId ;

        @Column(name = "level")
        private Integer level;



        @OneToOne(fetch = FetchType.LAZY, optional = true)
        @JoinColumn(name = "glossary_manage_id",
                foreignKey = @ForeignKey(name = "fk_glossary_glossary_manage"))
        @JsonIgnore
        @EqualsAndHashCode.Include
        private GlossaryManage glossaryManage;




        @JsonIgnore
        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "parent_id") // Liên kết đến chính bảng Identifier
        @ToString.Exclude @EqualsAndHashCode.Exclude
        private Glossary glossaryParent;


        @OneToMany(mappedBy = "glossaryParent", cascade = CascadeType.ALL, orphanRemoval = true)
        @JsonIgnore
        private List<Glossary> children = new ArrayList<>();


        @ManyToOne(fetch = FetchType.LAZY)
        @JoinColumn(name = "tenant_id")
        @JsonIgnore
        private Tenant tenant;

        @PrePersist
        public void assignTenantBeforeInsert() {
            if (this.tenant == null) {
                String tenantId = TenantContextHolder.getTenantId();
                if (tenantId != null) {
                    Tenant t = new Tenant();
                    t.setTenantId(tenantId); // chỉ cần set ID, Hibernate sẽ hiểu
                    this.tenant = t;
                }
            }
        }
    }