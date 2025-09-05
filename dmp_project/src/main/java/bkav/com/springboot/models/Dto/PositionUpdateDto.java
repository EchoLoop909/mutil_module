package bkav.com.springboot.models.Dto;

import lombok.Data;

@Data
public class PositionUpdateDto {

    private Long id;
    private String name;
//    private Long unit_level;
//    private Long parent_id;
//    private Boolean status;
    private String level;
}
