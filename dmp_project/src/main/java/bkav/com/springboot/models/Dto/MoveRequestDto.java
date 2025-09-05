package bkav.com.springboot.models.Dto;

import lombok.Data;

@Data
public class MoveRequestDto {

    private String sourceId;
    private String destinationId;
}
