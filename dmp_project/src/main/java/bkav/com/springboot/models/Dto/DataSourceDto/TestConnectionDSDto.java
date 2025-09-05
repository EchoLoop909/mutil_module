package bkav.com.springboot.models.Dto.DataSourceDto;

import lombok.Data;

@Data
public class TestConnectionDSDto {

    private String host;
    private int port;
    private String databaseName;
    private String username;
    private String password;
    private int testcon_type;

}
