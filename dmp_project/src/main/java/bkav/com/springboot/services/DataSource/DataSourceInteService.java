package bkav.com.springboot.services.DataSource;

import bkav.com.springboot.models.Dto.DataSourceDto.DataSourceInsertDto;
import bkav.com.springboot.models.Dto.DataSourceDto.DataSourceUpdateDto;
import bkav.com.springboot.models.Dto.DataSourceDto.DeleteDto;
import bkav.com.springboot.models.Dto.DataSourceDto.TestConnectionDSDto;
import org.springframework.http.ResponseEntity;

public interface DataSourceInteService {
    Object getList(Long id, String identifier, int pageIdx, int pageSize, String ip);

    ResponseEntity<?> insert(DataSourceInsertDto dto, String ip);

    ResponseEntity<?> insertDataSource(DataSourceInsertDto dto, String ip);

    ResponseEntity<?> testConnection(TestConnectionDSDto dto);

    ResponseEntity<?> update(DataSourceUpdateDto dto, String ip);

    ResponseEntity<?> delete(DeleteDto deleteDto, String ip);


    ResponseEntity<?> updateSingle(DataSourceUpdateDto dto, String ip);


    Object getListByDataService(Long id, int pageIdx, int pageSize, String ip);

    Object getByDataSourceId(Long id, String ip);
}
