package bkav.com.springboot.models.Dto.TrinoDto;


import lombok.Data;

@Data
public class ExecuteQueryDataMartDto {
    private String catalog;        // ví dụ: lgsp_mysql
    private String schema;         // ví dụ: lgsp
    private String sql;            // câu SQL bất kỳ
    private Integer timeoutSec;    // optional, mặc định 120s
    private Integer maxRows;       // optional, mặc định 500_000
}