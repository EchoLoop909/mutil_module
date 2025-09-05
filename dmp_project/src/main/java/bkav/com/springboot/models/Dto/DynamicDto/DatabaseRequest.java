package bkav.com.springboot.models.Dto.DynamicDto;

import lombok.Data;

@Data
public class DatabaseRequest {
    private String host;
    private int port;
    private String databaseName;
    private String username;
    private String password;
    private String tableName;
}
