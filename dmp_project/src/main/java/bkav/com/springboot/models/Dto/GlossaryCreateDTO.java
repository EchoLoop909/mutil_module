package bkav.com.springboot.models.Dto;

import lombok.Data;

@Data
public class GlossaryCreateDTO {
    private String name;
    private String description;
    private Long parentId;
}
