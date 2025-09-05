package bkav.com.springboot.models.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DataFieldDto {

    private String id;
    private String name;
    private String description;
    private String type;
    private String tableId;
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
