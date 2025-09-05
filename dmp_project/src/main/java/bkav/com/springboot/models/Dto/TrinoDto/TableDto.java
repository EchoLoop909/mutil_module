package bkav.com.springboot.models.Dto.TrinoDto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TableDto {
    private String table;     // table_name
    private String type;      // TABLE | VIEW | ...
}