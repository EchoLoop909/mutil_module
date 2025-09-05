package bkav.com.springboot.services.impl;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.models.Dto.ResponseMess;
import bkav.com.springboot.models.Dto.TableInsertDto;
import bkav.com.springboot.models.Dto.TableUpdateDto;
import bkav.com.springboot.models.Entities.ActivityLog;
import bkav.com.springboot.models.Entities.Catalog;
import bkav.com.springboot.models.Entities.DataTable;
import bkav.com.springboot.models.Entities.Schema;
import bkav.com.springboot.models.Enum.CharacterSet;
import bkav.com.springboot.models.Enum.Collation;
import bkav.com.springboot.repository.ActivityLogRepository;
import bkav.com.springboot.repository.DataFieldRepository;
import bkav.com.springboot.repository.SchemaRepository;
import bkav.com.springboot.repository.TableRepository;
import bkav.com.springboot.services.TableService;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import javax.transaction.Transactional;
import java.util.*;

@Service
public class TableServiceImpl implements TableService {

    private static final Logger logger = LoggerFactory.getLogger(TableServiceImpl.class);

    @Autowired
    private SchemaRepository schemaRepository;

    @Autowired
    ModelMapper modelMapper;

    @Autowired
    ActivityLogRepository activityLogRepository;

    @Autowired
    private TableRepository tableRepository;

    @Autowired
    private DataFieldRepository dataFieldRepository;

    @Override
    @Transactional
    public ResponseEntity<?> insert_data(TableInsertDto dto, CharacterSet charSet, Collation collation, String ip) {
        String content = "admin table insert";
        int type = 1;
        try {
            logger.info("Start insert_data Table");

            boolean exists = tableRepository.checkIfNameExists(dto.getSchemaId(), dto.getName()) == 1;

            if (exists) {
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLogSave);
                return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST, new ResponseMess(0, dto.getName() + " really exsit "));
            }

            Optional<Schema> schema = Optional.of(schemaRepository.getById(dto.getSchemaId()));
            if (schema.isPresent()) {
                DataTable table = modelMapper.map(dto, DataTable.class);
                table.setCreateBy("admin");
                table.setCreateTime(new Date());
                table.setSchema(schema.get());
                table.setCharacterSet(charSet);
                table.setCollation(collation);
                boolean createTableMySQL = createTableMySQL(schema.get().getCatalog(), schema.get().getName(), dto.getName(), charSet, collation);
                if (!createTableMySQL) {
                    ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
                    activityLogRepository.save(activityLogSave);
                    return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST, new ResponseMess(0,"Create Table Fail "));
                } else {
                    tableRepository.save(table);
                    dataFieldRepository.saveAll(table.getDataFields());
                    ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
                    activityLogRepository.save(activityLogSave);
                    return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "INSERT SUCCESSFULLY"));
                }
            } else {
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLogSave);
                return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST, new ResponseMess(0, "Schema Id does not exist"));
            }
        } catch (Exception e) {
            logger.error("❌ Error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR, new ResponseMess(50, "Error occurred"));
        }
    }

    @Override
    @Transactional
    public ResponseEntity<?> update_data(TableUpdateDto dto, CharacterSet charSet, Collation collation, String ip) {
        String content = "admin table update";
        int type = 1;

        try {
            logger.info("Start update_data Table");

            Optional<DataTable> optionalTable = tableRepository.findById(dto.getId().toString());
            if (!optionalTable.isPresent()) {
                return ResponseHelper.getResponseSearchMess(HttpStatus.NOT_FOUND, new ResponseMess(0, "Table not found"));
            }

            DataTable table = optionalTable.get();
            String oldName = table.getName();
            String newName = dto.getName();
            Schema schema = table.getSchema();
            Catalog catalog = schema.getCatalog();

            boolean success = alterTableMySQL(catalog, schema.getName(), charSet, collation, oldName, dto);
            if (!success) {
                return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST, new ResponseMess(0, "Update table failed in MySQL"));
            }

            table.setName(newName);
            table.setUpdateBy("admin");
            table.setModifyTime(new Date());
            tableRepository.save(table);

            ActivityLog activityLog = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "PUT");
            activityLogRepository.save(activityLog);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(1, "UPDATE SUCCESSFULLY"));
        } catch (Exception e) {
            logger.error("❌ Error: " + e.getMessage());
            ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "PUT");
            activityLogRepository.save(activityLog);
            return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR, new ResponseMess(50, "Error occurred"));
        }
    }

    @Override
    @Transactional
    public ResponseEntity<?> delete_data(UUID tableId, String ip) {
        String content = "admin table delete";
        int type = 1;

        try {
            logger.info("Start delete_data Table");

            Optional<DataTable> optionalTable = tableRepository.findById(tableId.toString());
            if (!optionalTable.isPresent()) {
                return ResponseHelper.getResponseSearchMess(HttpStatus.NOT_FOUND, new ResponseMess(0, "Table not found"));
            }

            DataTable table = optionalTable.get();
            String tableName = table.getName();
            Schema schema = table.getSchema();
            Catalog catalog = schema.getCatalog();

            boolean deleted = dropTableMySQL(catalog, schema.getName(), tableName);
            if (!deleted) {
                return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST, new ResponseMess(0, "Delete table failed in MySQL"));
            }

            // Xóa dữ liệu liên quan trong repository nếu cần (ví dụ: data fields)
            dataFieldRepository.deleteByTableId(table.getId());
            tableRepository.deleteById(tableId.toString());

            ActivityLog activityLog = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "DELETE");
            activityLogRepository.save(activityLog);

            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(1, "DELETE SUCCESSFULLY"));
        } catch (Exception e) {
            logger.error("❌ Error: " + e.getMessage());
            ActivityLog activityLog = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "DELETE");
            activityLogRepository.save(activityLog);
            return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR, new ResponseMess(50, "Error occurred"));
        }
    }

    public boolean dropTableMySQL(Catalog catalog, String schemaName, String tableName) {
        String jdbcUrl = "jdbc:mysql://" + catalog.getHost() + ":" + catalog.getPort() + "/" + schemaName;
        String user = catalog.getUserName();
        String password = catalog.getPassword();

        String dropSQL = "DROP TABLE IF EXISTS `" + tableName + "`";

        try (Connection conn = DriverManager.getConnection(jdbcUrl, user, password);
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate(dropSQL);
            logger.info("✅ Dropped table: " + tableName);
            return true;
        } catch (SQLException e) {
            logger.error("❌ Failed DROP TABLE: " + e.getMessage());
            return false;
        }
    }


    public boolean alterTableMySQL(Catalog catalog, String schemaName, CharacterSet characterSet, Collation collation, String oldName, TableUpdateDto dto) {
        String jdbcUrl = "jdbc:mysql://" + catalog.getHost() + ":" + catalog.getPort() + "/" + schemaName;
        String user = catalog.getUserName();
        String password = catalog.getPassword();

        List<String> alterClauses = new ArrayList<>();

        // Đổi tên bảng
        boolean rename = !oldName.equals(dto.getName());
        if (rename) {
            alterClauses.add("RENAME TO " + dto.getName());
        }

        // Engine
        if (dto.getEngine() != null && !dto.getEngine().isEmpty()) {
            alterClauses.add("ENGINE = " + dto.getEngine());
        }

        // Charset
        if (characterSet != null) {
            alterClauses.add("DEFAULT CHARACTER SET = " + characterSet);
        }

        // Collation
        if (collation != null) {
            alterClauses.add("DEFAULT COLLATE = " + collation);
        }

        if (alterClauses.isEmpty()) return true;

        String alterSQL = "ALTER TABLE " + oldName + " " + String.join(", ", alterClauses);

        try (Connection conn = DriverManager.getConnection(jdbcUrl, user, password);
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate(alterSQL);
            logger.info("✅ Executed SQL: " + alterSQL);
            return true;
        } catch (SQLException e) {
            logger.error("❌ Failed ALTER TABLE: " + e.getMessage());
            return false;
        }
    }


    public boolean createTableMySQL(Catalog catalog, String schemaName, String tableName, CharacterSet characterSet, Collation collation) {
        String jdbcUrl = "jdbc:mysql://" + catalog.getHost() + ":" + catalog.getPort() + "/" + schemaName;
        String user = catalog.getUserName();
        String password = catalog.getPassword();

        // Câu lệnh SQL tạo bảng với charset và collation
        String createTableSQL = "CREATE TABLE IF NOT EXISTS `" + tableName + "` (" +
                "Id INT AUTO_INCREMENT PRIMARY KEY" +
                ") CHARACTER SET " + characterSet.toString() + " COLLATE " + collation.toString();

        try (Connection connection = DriverManager.getConnection(jdbcUrl, user, password);
             Statement statement = connection.createStatement()) {

            statement.executeUpdate(createTableSQL);
            logger.info("✅ Table '" + tableName + "' created successfully in database '" + schemaName + "' with charset " + characterSet + " and collation " + collation);
            return true;
        } catch (SQLException e) {
            logger.error("❌ Failed to create table: " + e.getMessage());
            return false;
        }
    }

}
