package bkav.com.springboot.models.Dto.DataSourceDto;

import bkav.com.springboot.models.Enum.DataSourceEngine;
import lombok.Data;

@Data
public class DataSourceInsertDto {
    private String name;

    private int type;

    private DataSourceEngine engine;

    private String driver;

    private String url;

    private String username;

    private String password;

/*
    private String authClass;

    private String carbonUsername;

    private String dbUsername;

    private String dbPassword;
*/

//    private List<Long> queries;

//    private Long dataservice;
}
