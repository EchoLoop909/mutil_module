package bkav.com.springboot.models.Dto.GlossaryDto;

import lombok.Data;

@Data
public class GlossaryUpdateDto {

    private Long id;
    private String name;
    private String description;
}
