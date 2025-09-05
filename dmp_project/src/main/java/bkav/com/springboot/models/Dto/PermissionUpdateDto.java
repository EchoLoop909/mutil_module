package bkav.com.springboot.models.Dto;

import lombok.Data;

import java.util.List;

@Data
public class PermissionUpdateDto {
    private Long id;
    private String namePermission;
    private String modulePermission;
    private String description;
    private List<Long> roleId;
}
