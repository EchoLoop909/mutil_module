package bkav.com.springboot.models.Dto;

import lombok.Data;

@Data
public class WorkspaceUpdateDto {
    private Long id;
//    private Long workspaceManageId;
    private String name;
    private String description;
}
