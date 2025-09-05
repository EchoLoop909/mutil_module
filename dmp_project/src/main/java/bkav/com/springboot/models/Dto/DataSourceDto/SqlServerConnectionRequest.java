package bkav.com.springboot.models.Dto.DataSourceDto;

import lombok.Data;

@Data
public class SqlServerConnectionRequest {
    private String host;
    private int port;
    private String database;
    private String username;
    private String password;
}