package bkav.com.springboot.models.Dto;

import lombok.Data;

import java.util.List;

@Data
public class RoleGroupPagePermissionInsertDto {
//    List<Integer> pages ;
    List<Integer> permissions;
    List<Integer> users;
    private String name;
    private String description;
    private boolean status;
//    private boolean delete;
}
