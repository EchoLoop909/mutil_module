package bkav.com.springboot.models.Dto.TrinoDto;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class QueryResult {
    private String id;                       // query id
    private String state;                    // FINISHED / FAILED / ...
    private String infoUri;                  // link UI Trino
    private String updateType;               // nếu DDL/DML
    private List<Map<String, Object>> columns; // [{name,type}, ...] nếu SELECT
    private List<List<Object>> data;         // [[...], [...]] nếu SELECT
    private String message;
    private String error;                    // message nếu FAILED
}