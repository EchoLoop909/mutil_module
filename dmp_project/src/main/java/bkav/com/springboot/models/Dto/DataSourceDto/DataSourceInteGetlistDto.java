package bkav.com.springboot.models.Dto.DataSourceDto;

//import bkav.com.springboot.models.Entities.DataServiceInteg.DataService;
//import bkav.com.springboot.models.Entities.DataServiceInteg.Query;
import bkav.com.springboot.models.Enum.DataSourceEngine;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;

import java.util.Set;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class DataSourceInteGetlistDto {

    private Long id;

    private String name;

    private String type;

    private DataSourceEngine engine;

    private String driver;

    private String url;

    private String ds_type ;


    private String username;

    private String password;
    private String dataSource_type;
//    private Set<DynamicAuthentication> dynamicAuths;

//    @JsonIgnore
//    private Set<Query> queries;

    private String dbName;
    private int typeInt;

    private String referenceId;

//    private DataService service;
}
