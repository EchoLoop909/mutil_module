package bkav.com.springboot.models.Dto.TrinoDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FieldDto {
    private String column;      // column_name
    private String dataType;    // data_type của Trino
    private Integer ordinal;    // ordinal_position
}