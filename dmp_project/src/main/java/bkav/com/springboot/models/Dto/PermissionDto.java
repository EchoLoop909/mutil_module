package bkav.com.springboot.models.Dto;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.List;

@Getter
@Setter
@Data
public class PermissionDto {
    private Long id;
    private String namePermission;
    private String modulePermission;
    private String nameRole;
    private String description;

    private List<RoleGroupDTO> roleGroupNames;
//    private String password;
}
