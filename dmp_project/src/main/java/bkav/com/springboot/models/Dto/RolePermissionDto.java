package bkav.com.springboot.models.Dto;

import bkav.com.springboot.models.Entities.Permission;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.util.Date;

@Data
public class RolePermissionDto {
    private Long id;
    private String nameRole;
    private String namePermission;
    private String modulePermission;
    private Date createTime = new Date();
    private Date updateTime = new Date();
    private String createBy;
    private String updateBy;
    private boolean status;
    private boolean delete;
    private Long role_id;
    private String description;

}
