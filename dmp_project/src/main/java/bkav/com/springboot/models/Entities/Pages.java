package bkav.com.springboot.models.Entities;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.io.Serializable;
import java.util.Date;

@Entity
@Data
@Table(name = "pages", uniqueConstraints = {
        @UniqueConstraint(columnNames = "Name")
})
@Getter
@Setter
public class Pages implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Id")
    private Long id;


    @JsonIgnore
    @Column(name = "CreateBy")
    private String createdBy;


    @JsonIgnore
    @Column(name = "UpdateBy")
    private String updatedBy;


    @JsonIgnore
//    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "CreateTime")
    private Date createTime;


    @JsonIgnore
//    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "UpdateTime")
    private Date updateTime;

    @NotBlank
    @Size(max = 255)
    @Column(name = "Name")
    private String name;

    @Column(name = "Status")
    private boolean status;

    @Column(name = "IsDelete")
    private boolean delete;

    @Column(name = "URL")
    private String url;

    @Column(name = "Icon")
    private String icon;

    @Column(name = "parentId")
    private Long parentId;

    @Column(name = "classAttribute")
    private String classAttribute;

    @Column(name = "level")
    private Long level;

    @Column(name = "menu_index")
    private Long menu_index;

    @Column(name = "priority_level")
    private Long priorityLevel;
}
