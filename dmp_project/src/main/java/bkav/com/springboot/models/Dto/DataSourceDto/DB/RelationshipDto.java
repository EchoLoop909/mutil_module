package bkav.com.springboot.models.Dto.DataSourceDto.DB;

import lombok.Data;

@Data
public class RelationshipDto {
    private String sourceTableId;
    private String targetTableId;
    private String sourceField;
    private String targetField;
    private String relationshipType;
}
