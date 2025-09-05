package bkav.com.springboot.models.Dto;

import lombok.Data;

import java.util.UUID;

@Data
public class SchemasInsertDto {

    private String name;
    private String description;
    private String catalogId;
}
