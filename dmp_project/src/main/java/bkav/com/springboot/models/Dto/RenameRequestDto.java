package bkav.com.springboot.models.Dto;

import lombok.Data;

@Data
public class RenameRequestDto {
    private String pathId;
    private String newName;
}
