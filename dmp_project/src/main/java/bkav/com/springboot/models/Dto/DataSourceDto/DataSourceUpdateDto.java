package bkav.com.springboot.models.Dto.DataSourceDto;

import bkav.com.springboot.models.Enum.DataSourceEngine;
import lombok.Data;

@Data
public class DataSourceUpdateDto {
    private  Long id;
    private String name;

    private int type;

    private DataSourceEngine engine;

    private String driver;

    private String url;

    private String username;

    private String password;

//    private Long dataservice;
}
