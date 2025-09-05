package bkav.com.springboot.models.Dto.DataSourceDto.DB;

import lombok.Data;

@Data
public class DatabaseConnectionDTO {
    private Long id;
    private String name;
    private Integer type;
    private String engine;
    private String driver;
    private String url;
    private String username;
    private String password;
    private String authClass;
    private String tenantId;
}
