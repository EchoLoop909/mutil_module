package bkav.com.springboot.services;

import bkav.com.springboot.models.Dto.ColumnMetadataDto;
import bkav.com.springboot.models.Dto.DataSourceDto.DB.TableResponseDto;
import bkav.com.springboot.models.Dto.SchemaSyncDto;
import bkav.com.springboot.models.Dto.SchemasInsertDto;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface SchemasService {

    ResponseEntity<?> insert_data (SchemasInsertDto schemasInsertDto, String ip);

    ResponseEntity<?> getTables (String schemaId, int pageIdx, int pageSize, String ip);

    ResponseEntity<?> get_list (String categoryId, String name, int pageIdx, int pageSize, String ip);

    ResponseEntity<?> sync (SchemaSyncDto syncDto, String ip);

    Resource exportSqlFile(Long schema) throws Exception;

//    void importSqlFile(Long dataSourceId, MultipartFile sqlFile) throws Exception;
    void importSqlFile(Long dataSourceId, Long backupId) throws Exception;

    ResponseEntity<?> getAllTablesFromDatabase(String id, String ip);

    ResponseEntity<?> getListTable(String tablename , String resourceId, String ip) throws Exception;

    ResponseEntity<?> getlisttable(String id, String ip);

    ResponseEntity<?> getlistData(String schemaId, String tableName, String ip);
}
