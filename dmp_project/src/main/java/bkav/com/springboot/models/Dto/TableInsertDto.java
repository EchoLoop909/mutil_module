package bkav.com.springboot.models.Dto;

import lombok.Data;

import java.util.UUID;

@Data
public class TableInsertDto {

    private String name;
    private String description;
    private String schemaId;
}
