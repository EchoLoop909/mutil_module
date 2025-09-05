package bkav.com.springboot.models.Dto.DataSourceDto.DB;

import lombok.Data;

@Data
public class DatabaseConnection {
    private Long id;
    private String url;
    private String username;
    private String password;
    private String driver;
}
