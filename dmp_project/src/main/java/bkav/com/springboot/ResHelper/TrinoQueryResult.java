package bkav.com.springboot.ResHelper;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TrinoQueryResult {
    private String id;
    private String state;
    private String updateType;
    private String infoUri;
    private List<TrinoColumn> columns;
    private List<List<Object>> data;
    private String message;
    private TrinoError error;
}
