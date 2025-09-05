package bkav.com.springboot.models.Dto;

import lombok.Data;

@Data
public class AppsInsertDto {
    private String name;
    private String description;
    private Long workspaceId;
}
