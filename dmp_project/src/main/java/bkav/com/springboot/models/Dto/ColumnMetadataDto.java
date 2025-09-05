package bkav.com.springboot.models.Dto;

import lombok.Data;

@Data
public class ColumnMetadataDto {
    private String fieldName;
    private String description;
    private String datatype;
    private int order;
    private int hasIndex;
    private int isRequire;
    private String displayName;
    private String formatType;
    private int isPrimaryKey;
}
