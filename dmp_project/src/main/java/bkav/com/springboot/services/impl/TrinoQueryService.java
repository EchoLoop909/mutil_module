package bkav.com.springboot.services.impl;

import bkav.com.springboot.models.Dto.TrinoDto.ExecuteQueryDataMartDto;
import bkav.com.springboot.models.Dto.TrinoDto.QueryResult;

import java.util.Map;

public interface TrinoQueryService {

    public Map<String, Object> execute(String catalog, String schema, String sql) ;
}
