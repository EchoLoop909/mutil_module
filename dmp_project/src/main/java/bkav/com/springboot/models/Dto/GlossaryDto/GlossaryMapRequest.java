package bkav.com.springboot.models.Dto.GlossaryDto;

import lombok.Data;

import java.util.Set;

@Data
public class GlossaryMapRequest {

    private String type;      // App, Dashbroards, DataFlows, Datapipelines, Datawarehouse, DataSource
    private Set<String> sourceId;    // id của bản ghi theo type
    private Long glossaryId;  //
}
