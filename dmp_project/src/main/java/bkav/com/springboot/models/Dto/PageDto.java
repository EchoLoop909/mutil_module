package bkav.com.springboot.models.Dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Column;
import java.io.Serializable;
import java.util.Date;

@Getter
@Setter
public class PageDto implements Serializable {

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

}
