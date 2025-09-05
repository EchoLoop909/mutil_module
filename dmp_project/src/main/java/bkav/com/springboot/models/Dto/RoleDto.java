package bkav.com.springboot.models.Dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.Column;
import java.util.Date;
import java.util.List;

@Getter
@Setter
public class RoleDto {

    private String name;
    private String createdBy;
    private String updatedBy;
    private boolean status;
    private boolean delete;
    private Date createTime;
    private Date updateTime;
    private String description;
    private List<Integer> permissions;
    private List<Integer> pages;
    private List<Integer> user;
}
