package bkav.com.springboot.models.Dto;

import lombok.Data;

import java.util.List;

@Data
public class RoleGroupPagePermissionUpdateDto {

    Long role_Id;

    List<Integer> permissions;
    List<Integer> users;

    private boolean status;
    private String description;
}
