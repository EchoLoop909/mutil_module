package bkav.com.springboot.models.Dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import java.util.Date;

@Data
public class PositionInsertDto {

    private String name;

    private Long unit_level;

    private Long parent_id;

    private Boolean status;

    @JsonIgnore
    private Date create_time = new Date();

    @JsonIgnore
    private Date modify_time = new Date();

    @JsonIgnore
    private String createBy;

    @JsonIgnore
    private String updateBy;

    private String level;
}
