package bkav.com.springboot.models.Dto;

import lombok.Data;

import java.util.UUID;

@Data
public class QueryDto {

    private String query;
    private String schemaId;
}
