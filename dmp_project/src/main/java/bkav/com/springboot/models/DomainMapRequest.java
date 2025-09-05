package bkav.com.springboot.models;

import lombok.Data;

@Data
public class DomainMapRequest {
    private String type;      // App, Dashbroards, DataFlows, Datapipelines, Datawarehouse, DataSource
    private String sourceId;    // id của bản ghi theo type
    private Long domainId;  //
}
