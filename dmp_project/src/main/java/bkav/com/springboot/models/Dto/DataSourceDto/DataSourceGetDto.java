package bkav.com.springboot.models.Dto.DataSourceDto;


import bkav.com.springboot.models.Enum.DataSourceEngine;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.Set;

@Data
@JsonIgnoreProperties
public class DataSourceGetDto {
    private Long id;

    private String name;

    private int type;

    private DataSourceEngine engine;

    private String driver;

    private String url;
//    private String host;
//    private String port;
//    private String database;

    private String username;

    private String password;

    private String dataSource_type ;

//    private Set<DynamicAuthentication> dynamicAuths;

//    @JsonIgnore
//    private Set<Query> queries;
//
//
//    private DataService service;
}
