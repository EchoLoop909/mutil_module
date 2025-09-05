package bkav.com.springboot.services.DataSource;

import bkav.com.springboot.models.Dto.DeleteDto;
import org.springframework.http.ResponseEntity;

public interface ExportedDatabaseInfoService {

    Object get_list_exported(Long dataSourceId, String databaseTypeName, int pageIdx, int pageSize, String ip);

    ResponseEntity<?> delete(DeleteDto deleteDto, String ip);
}
