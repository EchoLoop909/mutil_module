package bkav.com.springboot.models.Dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ColumnInfo {
    private String columnName;
    private String dataType;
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
