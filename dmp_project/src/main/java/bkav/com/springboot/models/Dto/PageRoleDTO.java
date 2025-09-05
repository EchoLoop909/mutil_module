package bkav.com.springboot.models.Dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.util.Date;

@Data
public class PageRoleDTO {
    private static final long serialVersionUID = 1L;

    private Long id;
    @JsonIgnore
    private String createdBy;
    @JsonIgnore
    private String updatedBy;
    @JsonIgnore
    private Date createTime;
    @JsonIgnore
    private Date updateTime;

    private String name;

    private boolean status;

    private boolean delete;

    private String url;

    private String icon;

    private long parentId;

    private String classAttribute;
    private Long level;
    private Long menu_index;
    private Long priorityLevel;
    private boolean display = false;
}
