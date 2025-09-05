package bkav.com.springboot.ResHelper;

import bkav.com.springboot.models.Dto.TrinoDto.TrinoError;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TrinoResponse {
    private String id;
    private String nextUri;
    private String infoUri;
    private String updateType;
    private TrinoStats stats;
    private List<TrinoColumn> columns;
    private List<List<Object>> data; // Dữ liệu query trả về (nếu có)
    private List<Object> warnings;
    private TrinoError error;
}

