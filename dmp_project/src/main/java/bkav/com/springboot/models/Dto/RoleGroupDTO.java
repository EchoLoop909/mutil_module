package bkav.com.springboot.models.Dto;

import lombok.Data;

@Data
public class RoleGroupDTO {
    private Long id;
    private String name;
    private String description;
    private boolean status;
    private boolean delete;
    private String tenantId;


}
