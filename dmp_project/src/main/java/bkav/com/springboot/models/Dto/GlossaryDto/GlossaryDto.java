package bkav.com.springboot.models.Dto.GlossaryDto;

import lombok.Data;

@Data
public class GlossaryDto {
    private String name;
    private String description;
    private Boolean isActive;
    private Long parentId;
}
