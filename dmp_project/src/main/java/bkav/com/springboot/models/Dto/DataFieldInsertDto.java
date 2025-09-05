package bkav.com.springboot.models.Dto;


import lombok.Data;

@Data
public class DataFieldInsertDto {
    private String tableId;
    private String name;
    private String type;
    private String description;

    private boolean isPrimaryKey;
    private boolean isUnique;
    private boolean isNotNull;
    private boolean isAutoIncrement;
    private boolean isGenerated;
    private boolean isBinary;
    private boolean isUnsigned;
    private boolean isZeroFill;

    private String defaultValue;
}
