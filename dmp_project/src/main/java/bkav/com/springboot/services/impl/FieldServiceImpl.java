package bkav.com.springboot.services.impl;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.models.Dto.DataFieldInsertDto;
import bkav.com.springboot.models.Dto.DataFieldUpdateDto;
import bkav.com.springboot.models.Dto.ResponseMess;
import bkav.com.springboot.models.Dto.TableInsertDto;
import bkav.com.springboot.models.Entities.*;
import bkav.com.springboot.repository.ActivityLogRepository;
import bkav.com.springboot.repository.DataFieldRepository;
import bkav.com.springboot.repository.SchemaRepository;
import bkav.com.springboot.repository.TableRepository;
import bkav.com.springboot.services.FieldService;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.sql.*;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;

@Service
public class FieldServiceImpl implements FieldService {

    private static final Logger logger = LoggerFactory.getLogger(FieldServiceImpl.class);

    @Autowired
    private SchemaRepository schemaRepository;

    @Autowired
    ModelMapper modelMapper;

    @Autowired
    ActivityLogRepository activityLogRepository;

    @Autowired
    private TableRepository dataTableRepository;

    @Autowired
    private DataFieldRepository dataFieldRepository;

    @Override
    @Transactional
    public ResponseEntity<?> insert_dataField(DataFieldInsertDto dto, String ip) {
        String content = "admin insert datafield";
        int type = 1;

        try {
            logger.info("Start insert_dataField");

            Optional<DataTable> optionalTable = dataTableRepository.findById(dto.getTableId());
            if (!optionalTable.isPresent()) {
                return ResponseHelper.getResponseSearchMess(HttpStatus.NOT_FOUND, new ResponseMess(0, "DataTable not found"));
            }

            DataTable dataTable = optionalTable.get();
            String tableName = dataTable.getName();

            // Lấy thông tin kết nối
            Schema schema = dataTable.getSchema();
            Catalog catalog = schema.getCatalog();
            String jdbcUrl = "jdbc:mysql://" + catalog.getHost() + ":" + catalog.getPort() + "/" + schema.getName();
            String user = catalog.getUserName();
            String password = catalog.getPassword();

            // Sinh ALTER TABLE ADD COLUMN
            String addColumnSQL = generateAddColumnSQL(tableName, dto);
            logger.info("Generated SQL: " + addColumnSQL);

            try (Connection conn = DriverManager.getConnection(jdbcUrl, user, password);
                 Statement stmt = conn.createStatement()) {
                stmt.execute(addColumnSQL);
            }

            // Tạo đối tượng DataField và lưu vào DB
            DataField newField = new DataField();
            newField.setId(UUID.randomUUID().toString());
            newField.setName(dto.getName());
            newField.setType(dto.getType());
            newField.setDescription(dto.getDescription());
            newField.setPrimaryKey(dto.isPrimaryKey());
            newField.setUnique(dto.isUnique());
            newField.setNotNull(dto.isNotNull());
            newField.setAutoIncrement(dto.isAutoIncrement());
            newField.setGenerated(dto.isGenerated());
            newField.setBinary(dto.isBinary());
            newField.setUnsigned(dto.isUnsigned());
            newField.setZeroFill(dto.isZeroFill());
            newField.setDefaultValue(dto.getDefaultValue());
            newField.setTable(dataTable);
            newField.setCreateBy("admin");
            newField.setUpdateBy("admin");
            newField.setCreateTime(new Date());
            newField.setModifyTime(new Date());

            dataFieldRepository.save(newField);

            ActivityLog activityLog = new ActivityLog(type, ip, 69L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLog);

            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(1, "INSERT SUCCESSFULLY"));

        } catch (Exception e) {
            logger.error("❌ Error: " + e.getMessage());
            ActivityLog activityLog = new ActivityLog(0, ip, 69L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLog);
            return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR, new ResponseMess(50, "Error occurred"));
        }
    }

    private String generateAddColumnSQL(String tableName, DataFieldInsertDto dto) {
        StringBuilder sb = new StringBuilder();
        sb.append("ALTER TABLE `").append(tableName).append("` ADD COLUMN `")
                .append(dto.getName()).append("` ").append(dto.getType());

        if (dto.isUnsigned()) sb.append(" UNSIGNED");
        sb.append(dto.isNotNull() ? " NOT NULL" : " NULL");

        if (dto.getDefaultValue() != null) {
            sb.append(" DEFAULT '").append(dto.getDefaultValue()).append("'");
        }

        if (dto.isAutoIncrement()) {
            sb.append(" AUTO_INCREMENT");
        }

        return sb.toString();
    }


    @Override
    @Transactional
    public ResponseEntity<?> update_dataField(DataFieldUpdateDto dto, String ip) {
        String content = "admin update datafield";
        int type = 1;

        try {
            logger.info("Start update_dataField");

            Optional<DataField> optionalDataField = dataFieldRepository.findById(dto.getId());
            if (!optionalDataField.isPresent()) {
                return ResponseHelper.getResponseSearchMess(HttpStatus.NOT_FOUND, new ResponseMess(0, "DataField not found"));
            }

            DataField dataField = optionalDataField.get();
            DataTable dataTable = dataField.getTable();
            if (dataTable == null) {
                return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST, new ResponseMess(0, "DataField is not associated with a DataTable"));
            }

            String tableName = dataTable.getName();
            System.out.println(tableName);
            String oldColumnName = dataField.getName();
            String newColumnName = dto.getName();

            // Lấy thông tin kết nối từ Catalog
            Schema schema = dataTable.getSchema();
            Catalog catalog = schema.getCatalog();
            String jdbcUrl = "jdbc:mysql://" + catalog.getHost() + ":" + catalog.getPort() + "/" + schema.getName();
            String user = catalog.getUserName();
            String password = catalog.getPassword();

            boolean hasData = hasDataInColumn(jdbcUrl, user, password, tableName, oldColumnName);

            String alterSql;
            if (hasData) {
                if (!oldColumnName.equals(newColumnName)) {
                    alterSql = "ALTER TABLE `" + tableName + "` RENAME COLUMN `" + oldColumnName + "` TO `" + newColumnName + "`";
                } else {
                    return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST,
                            new ResponseMess(0, "Column has data and no name change detected. Nothing to update."));
                }
            } else {
                alterSql = generateAlterSQL(tableName, oldColumnName, newColumnName, dto); // full update
            }
            logger.info("Generated SQL: " + alterSql);

            try (Connection conn = DriverManager.getConnection(jdbcUrl, user, password);
                 Statement stmt = conn.createStatement()) {
                System.out.println(alterSql);
                stmt.execute(alterSql);
            }

            dataField.setName(dto.getName());

            if (!hasData) {
                dataField.setType(dto.getType());
                dataField.setDescription(dto.getDescription());
                dataField.setPrimaryKey(dto.isPrimaryKey());
                dataField.setUnique(dto.isUnique());
                dataField.setNotNull(dto.isNotNull());
                dataField.setAutoIncrement(dto.isAutoIncrement());
                dataField.setGenerated(dto.isGenerated());
                dataField.setBinary(dto.isBinary());
                dataField.setUnsigned(dto.isUnsigned());
                dataField.setZeroFill(dto.isZeroFill());
                dataField.setDefaultValue(dto.getDefaultValue());
            }

            dataField.setUpdateBy("admin");
            dataField.setModifyTime(new Date());
            dataFieldRepository.save(dataField);

            ActivityLog activityLog = new ActivityLog(type, ip, 68L, "admin", content, new Date(), "PUT");
            activityLogRepository.save(activityLog);

            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(1, "UPDATE SUCCESSFULLY"));

        } catch (Exception e) {
            logger.error("❌ Error: " + e.getMessage());
            ActivityLog activityLog = new ActivityLog(0, ip, 68L, "admin", content, new Date(), "PUT");
            activityLogRepository.save(activityLog);
            return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR, new ResponseMess(50, "Error occurred"));
        }
    }

    @Override
    @Transactional
    public ResponseEntity<?> delete_dataField(String dataFieldId, String ip) {
        String content = "admin delete datafield";
        int type = 1;

        try {
            logger.info("Start delete_dataField");

            Optional<DataField> optionalDataField = dataFieldRepository.findById(dataFieldId);
            if (!optionalDataField.isPresent()) {
                return ResponseHelper.getResponseSearchMess(HttpStatus.NOT_FOUND, new ResponseMess(0, "DataField not found"));
            }

            DataField dataField = optionalDataField.get();
            DataTable dataTable = dataField.getTable();
            if (dataTable == null) {
                return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST, new ResponseMess(0, "DataField is not associated with a DataTable"));
            }

            String tableName = dataTable.getName();
            String columnName = dataField.getName();

            // Lấy thông tin kết nối
            Schema schema = dataTable.getSchema();
            Catalog catalog = schema.getCatalog();
            String jdbcUrl = "jdbc:mysql://" + catalog.getHost() + ":" + catalog.getPort() + "/" + schema.getName();
            String user = catalog.getUserName();
            String password = catalog.getPassword();

            boolean hasData = hasDataInColumn(jdbcUrl, user, password, tableName, columnName);
            if (hasData) {
                return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST,
                        new ResponseMess(0, "Cannot delete column because it contains data."));
            }

            String alterSql = "ALTER TABLE `" + tableName + "` DROP COLUMN `" + columnName + "`";
            logger.info("Generated SQL for delete: " + alterSql);

            try (Connection conn = DriverManager.getConnection(jdbcUrl, user, password);
                 Statement stmt = conn.createStatement()) {
                stmt.execute(alterSql);
            }

            dataFieldRepository.delete(dataField);

            ActivityLog activityLog = new ActivityLog(type, ip, 68L, "admin", content, new Date(), "DELETE");
            activityLogRepository.save(activityLog);

            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(1, "DELETE SUCCESSFULLY"));

        } catch (Exception e) {
            logger.error("❌ Error: " + e.getMessage());
            ActivityLog activityLog = new ActivityLog(0, ip, 68L, "admin", content, new Date(), "DELETE");
            activityLogRepository.save(activityLog);
            return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR, new ResponseMess(50, "Error occurred during delete"));
        }
    }


    private String generateAlterSQL(String tableName, String oldColumnName, String newColumnName, DataFieldUpdateDto dto) {
        StringBuilder sb = new StringBuilder();
        sb.append("ALTER TABLE `").append(tableName).append("` CHANGE COLUMN `")
                .append(oldColumnName).append("` `").append(newColumnName).append("` ")
                .append(dto.getType());

        if (dto.isUnsigned()) sb.append(" UNSIGNED");
        sb.append(dto.isNotNull() ? " NOT NULL" : " NULL");

        if (dto.getDefaultValue() != null) {
            sb.append(" DEFAULT '").append(dto.getDefaultValue()).append("'");
        }

        if (dto.isAutoIncrement()) {
            sb.append(" AUTO_INCREMENT");
        }

        return sb.toString();
    }

    private boolean hasDataInColumn(String jdbcUrl, String user, String password, String tableName, String columnName) throws SQLException {
        String countSql = "SELECT COUNT(`" + columnName + "`) FROM `" + tableName + "` WHERE `" + columnName + "` IS NOT NULL";
        try (Connection conn = DriverManager.getConnection(jdbcUrl, user, password);
             PreparedStatement stmt = conn.prepareStatement(countSql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        }
    }


}
