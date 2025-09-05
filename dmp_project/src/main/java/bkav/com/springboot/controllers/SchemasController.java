package bkav.com.springboot.controllers;

import bkav.com.springboot.models.Dto.ColumnMetadataDto;
import bkav.com.springboot.models.Dto.DataSourceDto.DB.TableResponseDto;
import bkav.com.springboot.models.Dto.SchemaSyncDto;
import bkav.com.springboot.models.Dto.SchemasInsertDto;
import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.services.SchemasService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(PathResources.Schemas)

@CrossOrigin(maxAge = 3600)
public class SchemasController {

    @Autowired
    private SchemasService schemasService;

    @PostMapping(PathResources.insert_data)
    public ResponseEntity<?> insert(@RequestBody SchemasInsertDto schemasDto,
                                    @RequestParam (defaultValue = "CMS") String channel,
                                    @RequestParam (defaultValue = "l4qf79ck") String transid,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return schemasService.insert_data(schemasDto,ip);
    }

    @GetMapping(PathResources.GET_SCHEMA_TABLES)
    public ResponseEntity<?> getTables(
            @RequestParam String schemaId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "100") int size,
            HttpServletRequest httpServletRequest) {

        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = (ip == null || ip.isEmpty()) ? httpServletRequest.getRemoteAddr() : ip;
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return schemasService.getTables(schemaId, page, size, ip);
    }


    @GetMapping(PathResources.get_list)
    public ResponseEntity<?> getlist(@RequestParam(required = true) String catalogId,
                                     @RequestParam(required = false) String name,
                                     @RequestParam(defaultValue = "1") int pageIdx,
                                     @RequestParam(defaultValue = "100") int pageSize,
                                     HttpServletRequest httpServletRequest){
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return  schemasService.get_list(catalogId , name , pageIdx -1, pageSize, ip);
    }

    @PostMapping(PathResources.sync)
    public ResponseEntity<?> sync(@RequestBody SchemaSyncDto syncDto,
                                  @RequestParam (defaultValue = "CMS") String channel,
                                  @RequestParam (defaultValue = "l4qf79ck") String transid,
                                  HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return schemasService.sync(syncDto,ip);
    }

    @GetMapping(PathResources.EXPORT)
    public ResponseEntity<Resource> exportSqlFile(@RequestParam Long dataSourceId) {
        try {
            // Gọi service để thực hiện logic xuất file
            Resource resource = schemasService.exportSqlFile(dataSourceId);

            // Trả về phản hồi tải file
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                    .header(HttpHeaders.CONTENT_TYPE, "application/octet-stream")
                    .body(resource);
        } catch (Exception e) {
            // Xử lý lỗi và trả về phản hồi lỗi
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ByteArrayResource(("Lỗi khi export schema: " + e.getMessage()).getBytes(StandardCharsets.UTF_8)));
        }
    }

//    @PostMapping(PathResources.IMPORT)
//    public ResponseEntity<?> importSql(
//            @RequestParam Long dataSourceId,
//            @RequestParam("file") MultipartFile sqlFile) {
//        try {
//            schemasService.importSqlFile(dataSourceId, sqlFile);
//            Map<String, Object> response = new HashMap<>();
//            response.put("status", "success");
//            response.put("message", "Import SQL thành công");
//            return ResponseEntity.ok(response);
//
//        } catch (Exception e) {
//            Map<String, Object> error = new HashMap<>();
//            error.put("status", "error");
//            error.put("message", "Lỗi khi import SQL: " + e.getMessage());
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
//
//        }
//    }

    @PostMapping(PathResources.IMPORT)
    public ResponseEntity<?> importSql(
            @RequestParam Long dataSourceId,
            @RequestParam Long backupId) {
        try {
            schemasService.importSqlFile(dataSourceId, backupId);

            Map<String, Object> response = new HashMap<>();
            response.put("status", "success");
            response.put("message", "Import SQL thành công");
            return ResponseEntity.ok(response);

        } catch (IllegalArgumentException e) {
            // Lỗi validate ID không khớp
            Map<String, Object> error = new HashMap<>();
            error.put("status", "error");
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);

        } catch (Exception e) {
            // Lỗi khác
            Map<String, Object> error = new HashMap<>();
            error.put("status", "error");
            error.put("message", "Lỗi khi import SQL: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }

    @GetMapping(PathResources.get_list_detail_table)
    public ResponseEntity<?> getTables(@RequestParam(required = false) String id,
                                             HttpServletRequest httpServletRequest){
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return  schemasService.getAllTablesFromDatabase(id, ip);
    }

    @GetMapping(PathResources.get_detail_field)
    public ResponseEntity<?> getListTable(@RequestParam(required = false) String tablename ,
                                                @RequestParam(required = false) String resourceId,
                                                HttpServletRequest httpServletRequest) throws Exception{
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return  schemasService.getListTable(tablename,resourceId, ip);
    }

    @GetMapping(PathResources.GetAllTableSchema)
    public ResponseEntity<?> getlisttable(@RequestParam String id,
                                          HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return schemasService.getlisttable(id,ip);
    }

    @GetMapping(PathResources.GetAllDataTable)
    public ResponseEntity<?> getListData(@RequestParam String schemaId,
                                          @RequestParam String tableName,
                                          HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return schemasService.getlistData(schemaId,tableName,ip);
    }
}
