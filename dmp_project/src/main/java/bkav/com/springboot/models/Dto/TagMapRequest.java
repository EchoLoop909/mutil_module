package bkav.com.springboot.models.Dto;

import lombok.Data;

@Data
public class TagMapRequest {
    private String type;
    private String sourceId;
    private Long tagId;
}
