package bkav.com.springboot.models.Dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

@Data
public class GetListPermission {

    private long id;
    private Boolean status;
    private String name_Permission;
    private String module_Permission;
    private Long role_id;
    private String name_role;
    RolePermissionDto rolePermissionDto;

}
