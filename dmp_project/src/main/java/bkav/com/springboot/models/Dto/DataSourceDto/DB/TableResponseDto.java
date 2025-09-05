package bkav.com.springboot.models.Dto.DataSourceDto.DB;

import lombok.Data;
import org.aspectj.asm.internal.Relationship;

import java.util.List;

@Data
public class TableResponseDto {
    private Long tableId;
    private String tableName;
    private String description;
    private List<RelationshipDto> relationships;
}
