package bkav.com.springboot.models.Dto.TrinoDto;

import lombok.Data;

import java.util.List;
import java.util.Map;


@Data
public class TrinoResponse {
    private String id;
    private String infoUri;
    private String nextUri;
    private Stats stats;
    private List<Map<String, Object>> columns;  // [{name,type},...]
    private List<List<Object>> data;            // [[...], [...]]
    private String updateType;                  // e.g. "CREATE TABLE"
    private TrinoError error;




}