package bkav.com.springboot.models.Dto;

import lombok.Data;

@Data
public class TagUpdateDto {
    private Long id;
    private String name;
//    private Boolean isActive;
    private String description;
}
