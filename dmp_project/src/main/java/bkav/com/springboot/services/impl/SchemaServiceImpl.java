package bkav.com.springboot.services.impl;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.helper.TableNameUtil;
import bkav.com.springboot.models.Dto.*;
import bkav.com.springboot.models.Dto.DataSourceDto.DB.RelationshipDto;
import bkav.com.springboot.models.Dto.DataSourceDto.DB.TableResponseDto;
import bkav.com.springboot.models.Entities.*;
import bkav.com.springboot.models.Entities.DataSource.DataSourceInte;
import bkav.com.springboot.payload.response.MessageResponse;
import bkav.com.springboot.payload.util.Message;
import bkav.com.springboot.payload.util.Status;
import bkav.com.springboot.repository.*;
import bkav.com.springboot.models.Entities.ActivityLog;
import bkav.com.springboot.models.Entities.Catalog;
import bkav.com.springboot.models.Entities.DataTable;
import bkav.com.springboot.models.Entities.Schema;
import bkav.com.springboot.payload.response.MessageResponse;
import bkav.com.springboot.payload.util.Message;
import bkav.com.springboot.payload.util.Status;
import bkav.com.springboot.repository.ActivityLogRepository;
import bkav.com.springboot.repository.CatalogRepository;
import bkav.com.springboot.repository.DataSource.DataSourceInteRepository;
import bkav.com.springboot.repository.DataTableRepository;
import bkav.com.springboot.repository.SchemaRepository;
import bkav.com.springboot.services.SchemasService;
import com.google.common.collect.Table;
import org.apache.commons.jexl3.JxltEngine;
import org.apache.spark.sql.SparkSession;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.sql.DataSource;
import javax.transaction.Transactional;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Collectors;

import static java.sql.DriverManager.getConnection;

@Service
public class SchemaServiceImpl implements SchemasService {

    private static final Logger logger = LoggerFactory.getLogger(SchemaServiceImpl.class);

    @Autowired
    private SchemaRepository schemaRepository;

    @Autowired
    private TableRepository tableRepository;

    @Autowired
    private CatalogRepository catalogRepository;

    @Autowired
    private DataTableRepository dataTableRepository;

    @Autowired
    ModelMapper modelMapper;

    @Autowired
    ActivityLogRepository activityLogRepository;

    @Autowired
    private ExportedDatabaseInfoRepository exportedDatabaseInfoRepository;

    @Autowired
    private SparkSession spark;

    private static final List<String> EXCLUDED_SCHEMAS = Arrays.asList(
            "information_schema", "performance_schema", "mysql", "sys"
    );
    @Autowired
    private FieldRepository fieldRepository;
    @Autowired
    private DataSourceInteRepository dataSourceInteRepository;
    private DataSource dataSource;

    @Override
    @Transactional
    public ResponseEntity<?> insert_data(SchemasInsertDto dto, String ip) {
        String content = "admin schema insert";
        int type = 1;
        try {
            logger.info("Start insert_data Schemas");

            boolean exists = schemaRepository.checkIfNameExists(dto.getCatalogId(), dto.getName()) == 1;

            if (exists) {
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLogSave);
                return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST, new ResponseMess(0, dto.getName() + " really exsit "));
            }

            Optional<Catalog> catalog = Optional.of(catalogRepository.findById(dto.getCatalogId()).get());
            if (catalog.isPresent()) {
                Schema schema = modelMapper.map(dto, Schema.class);
                schema.setCreateBy("admin");
                schema.setCreateTime(new Date());
                schema.setCatalog(catalog.get());

                boolean createSchemaMySQL = createSchemaMySQL(catalog.get(), dto.getName());
                if (!createSchemaMySQL) {
                    ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
                    activityLogRepository.save(activityLogSave);
                    return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST, new ResponseMess(0, "CreateSchemas Fail "));
                } else {
                    schemaRepository.save(schema);
                    ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
                    activityLogRepository.save(activityLogSave);
                    return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "INSERT SUCCESSFULLY"));
                }
            } else {
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLogSave);
                return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST, new ResponseMess(0, "Catalog Id does not exist"));
            }
        } catch (Exception e) {
            logger.error("❌ Error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR, new ResponseMess(50, "Error occurred"));
        }
    }

    @Override
    public ResponseEntity<?> getTables(String schemaId,int pageIdx, int pageSize, String ip) {
        String content = "Admin get tables";
        int type = 1;
        try {
            logger.info("Start getTables with schemaId={}; pageIdx={}; pageSize={} ", schemaId, pageIdx, pageSize);

            if (!schemaRepository.existsById(schemaId)) {
                logger.warn("SchemaId {} not found", schemaId);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new MessageResponse(Status.NOT_EXITS, "TableId not found", false, true));
            }

            List<DataTable> allTables = dataTableRepository.findBySchema_Id(schemaId);
            logger.info("Total number of tables: {}", allTables.size());

            allTables.sort(Comparator.comparing(DataTable::getName));

            int startIdx = (pageIdx - 1) * pageSize;
            if (startIdx >= allTables.size()) {
                startIdx = allTables.size();
            }
            int endIdx = Math.min(startIdx + pageSize, allTables.size());
            List<DataTable> pageTables = allTables.subList(startIdx, endIdx);

            List<DataTableDto> dtoList = pageTables.stream()
                    .map(table -> modelMapper.map(table, DataTableDto.class))
                    .collect(Collectors.toList());
            dtoList.forEach(dto -> dto.setSchemaId(schemaId));
            Map<String, Object> responseMap = new HashMap<>();
            responseMap.put("tables", dtoList);

            logger.info("GetTables completed successfully.");
            activityLogRepository.save(new ActivityLog(type, ip, 67L, "admin", content, new Date(), "GET"));
            return ResponseHelper.getResponses(responseMap, dtoList.size(),
                    (int) Math.ceil((double) allTables.size() / pageSize), HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error: " + e.getMessage());
            activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET"));
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }


    public boolean createSchemaMySQL(Catalog catalog, String schemaName) {
        String jdbcUrl = "jdbc:mysql://" + catalog.getHost() + ":" + catalog.getPort() + "/";
        String user = catalog.getUserName();
        String password = catalog.getPassword();

        String createSchemaSQL = "CREATE DATABASE IF NOT EXISTS " + schemaName;
        logger.info("SQL: " + createSchemaSQL);
        try (Connection connection = DriverManager.getConnection(jdbcUrl, user, password);
             Statement statement = connection.createStatement()) {

            statement.executeUpdate(createSchemaSQL);

            logger.info("✅ Connection: " + catalog.getName() + " | Database '" + schemaName + "' created successfully!");
            return true;
        } catch (SQLException e) {
            logger.error("❌ Failed to create schema: " + e.getMessage());
            return false;
        }
    }

    @Override
    public ResponseEntity<?> get_list(String categoryId, String name, int pageIdx, int pageSize, String ip) {
        int type = 1;
        String content = "admin schema get_list";
        try {
            // Kiểm tra categoryId có tồn tại không
            boolean exists = schemaRepository.existsByCatalog_Id(categoryId);
            if (!exists) {
                return ResponseEntity.badRequest().body(new MessageResponse(Status.FAIL, "Id not found", false, true));
            }

            List<Schema> results;
            Pageable paging = PageRequest.of(pageIdx, pageSize);
            Page<Schema> schemaPage;

            if (name == null || name.isEmpty()) {
                schemaPage = schemaRepository.findByCatalog_Id(categoryId, paging);
            } else {
                schemaPage = schemaRepository.findByNameContainingAndCatalog_Id(name, categoryId, paging);
            }

            results = schemaPage.getContent();
            logger.info("get list schema success, page: " + pageIdx + ", size: " + pageSize);

            // Lưu log hoạt động
            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);

            return ResponseHelper.getResponses(results, schemaPage.getTotalElements(), schemaPage.getTotalPages(), HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error: " + e.getMessage());
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

    @Override
    @Transactional
    public ResponseEntity<?> sync(SchemaSyncDto dto, String ip) {
        String content = "admin schema sync";
        int type = 1;
        try {
            logger.info("Start sync Schemas, DataTables, and DataFields");

            Optional<Catalog> catalogOpt = Optional.of(catalogRepository.getById(dto.getCatalogId()));

            if (catalogOpt.isPresent()) {
                Catalog catalog = catalogOpt.get();

                // 1️⃣ Lấy danh sách schema hiện có trong DB
                List<Schema> existingSchemas = schemaRepository.findByCatalog(catalog);
                Map<String, Schema> schemaMap = existingSchemas.stream()
                        .collect(Collectors.toMap(Schema::getName, schema -> schema));

                // 2️⃣ Lấy danh sách schema từ MySQL và loại bỏ schemas hệ thống
                List<String> schemasRaw = getAllSchemasMysql(catalog)
                        .stream()
                        .filter(schema -> !EXCLUDED_SCHEMAS.contains(schema))
                        .collect(Collectors.toList());

                List<Schema> newSchemas = new ArrayList<>();

                // 🔥 Tìm các schema cần xóa (tồn tại trong DB nhưng không còn trong MySQL)
                List<Schema> schemasToDelete = existingSchemas.stream()
                        .filter(schema -> !schemasRaw.contains(schema.getName()))
                        .collect(Collectors.toList());

                // 🔹 Duyệt danh sách schema từ MySQL để đồng bộ
                for (String schemaName : schemasRaw) {
                    Schema schema;
                    if (schemaMap.containsKey(schemaName)) {
                        // Schema đã tồn tại, cập nhật thời gian
                        schema = schemaMap.get(schemaName);
                        schema.setModifyTime(new Date());
                    } else {
                        // Schema mới, thêm vào danh sách insert
                        schema = new Schema();
                        schema.setCreateBy("admin");
                        schema.setCreateTime(new Date());
                        schema.setModifyTime(new Date());
                        schema.setCatalog(catalog);
                        schema.setName(schemaName);
                    }

                    // 3️⃣ Đồng bộ DataTables cho schema này
                    List<String> tableNames = getAllTablesMysql(catalog, schemaName);
                    List<DataTable> dataTables = new ArrayList<>();

                    for (String tableName : tableNames) {
                        DataTable dataTable = new DataTable();
                        dataTable.setSchema(schema);
                        dataTable.setName(tableName);
                        dataTable.setCreateTime(new Date());
                        dataTable.setModifyTime(new Date()); // ✅ Cập nhật modifyTime cho bảng

                        // 4️⃣ Đồng bộ DataFields cho bảng này
                        List<ColumnInfo> columns = getAllColumnsMysql(catalog, schemaName, tableName);
                        List<DataField> dataFields = new ArrayList<>();

                        for (ColumnInfo column : columns) {
                            DataField dataField = new DataField();
                            dataField.setTable(dataTable);
                            dataField.setName(column.getColumnName());
                            dataField.setType(column.getDataType());
                            dataField.setPrimaryKey(column.isPrimaryKey());
                            dataField.setUnique(column.isUnique());
                            dataField.setNotNull(column.isNotNull());
                            dataField.setAutoIncrement(column.isAutoIncrement());
                            dataField.setGenerated(column.isGenerated());
                            dataField.setBinary(column.isBinary());
                            dataField.setUnsigned(column.isUnsigned());
                            dataField.setZeroFill(column.isZeroFill());
                            dataField.setDefaultValue(column.getDefaultValue());
                            dataField.setCreateTime(new Date());
                            dataField.setModifyTime(new Date()); // ✅ Cập nhật modifyTime cho field
                            dataFields.add(dataField);
                        }

                        dataTable.setDataFields(dataFields);
                        dataTables.add(dataTable);
                    }

                    schema.setTables(dataTables);
                    newSchemas.add(schema);
                }

                // 5️⃣ Xóa các schema không còn tồn tại trong MySQL
                if (!schemasToDelete.isEmpty()) {
                    for (Schema schema : schemasToDelete) {
                        List<DataTable> tables = new ArrayList<>(schema.getTables());

                        for (DataTable table : tables) {
                            List<DataField> fields = new ArrayList<>(table.getDataFields());

                            fieldRepository.deleteAll(fields);
                            table.getDataFields().clear();
                            tableRepository.delete(table);
                        }

                        schema.getTables().clear();
                        schemaRepository.save(schema);
                    }

                    schemaRepository.deleteAll(schemasToDelete);
                }




                // 6️⃣ Lưu dữ liệu mới vào DB
                schemaRepository.saveAll(newSchemas);

                // 7️⃣ Ghi log hoạt động
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLogSave);

                return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "SYNC SCHEMAS, TABLES & FIELDS SUCCESSFULLY"));
            } else {
                // Nếu catalog không tồn tại
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLogSave);
                return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST, new ResponseMess(0, "Catalog Id does not exist"));
            }
        } catch (Exception e) {
            logger.error("❌ Error: " + e.getMessage());

            // Ghi log lỗi
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLogSave);

            return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR, new ResponseMess(50, "Error occurred"));
        }
    }





    public List<String> getAllSchemasMysql(Catalog catalog) {
        List<String> schemas = new ArrayList<>();
        String jdbcUrl = "jdbc:mysql://" + catalog.getHost() + ":" + catalog.getPort() + "/";

        try (Connection connection = DriverManager.getConnection(jdbcUrl, catalog.getUserName(), catalog.getPassword());
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT SCHEMA_NAME FROM INFORMATION_SCHEMA.SCHEMATA")) {

            while (resultSet.next()) {
                schemas.add(resultSet.getString("SCHEMA_NAME"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return schemas;
    }

    public List<String> getAllTablesMysql(Catalog catalog, String schemaName) {
        List<String> tables = new ArrayList<>();
        String jdbcUrl = "jdbc:mysql://" + catalog.getHost() + ":" + catalog.getPort() + "/" + schemaName;

        try (Connection connection = DriverManager.getConnection(jdbcUrl, catalog.getUserName(), catalog.getPassword());
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = ?")) {

            statement.setString(1, schemaName);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                tables.add(resultSet.getString("TABLE_NAME"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return tables;
    }

    public List<ColumnInfo> getAllColumnsMysql(Catalog catalog, String schemaName, String tableName) {
        List<ColumnInfo> columns = new ArrayList<>();
        String jdbcUrl = "jdbc:mysql://" + catalog.getHost() + ":" + catalog.getPort() + "/" + schemaName;

        try (Connection connection = DriverManager.getConnection(jdbcUrl, catalog.getUserName(), catalog.getPassword());
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT COLUMN_NAME, COLUMN_TYPE, IS_NULLABLE, COLUMN_DEFAULT, EXTRA, COLUMN_KEY, " +
                             "GENERATION_EXPRESSION, COLLATION_NAME " +
                             "FROM INFORMATION_SCHEMA.COLUMNS " +
                             "WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ?")) {

            statement.setString(1, schemaName);
            statement.setString(2, tableName);
            ResultSet resultSet = statement.executeQuery();

            while (resultSet.next()) {
                String columnName = resultSet.getString("COLUMN_NAME");
                String columnType = resultSet.getString("COLUMN_TYPE");
                String isNullable = resultSet.getString("IS_NULLABLE");
                String columnDefault = resultSet.getString("COLUMN_DEFAULT");
                String extra = resultSet.getString("EXTRA");
                String columnKey = resultSet.getString("COLUMN_KEY");
                String generationExpression = resultSet.getString("GENERATION_EXPRESSION");
                String collationName = resultSet.getString("COLLATION_NAME");

                boolean isPrimaryKey = "PRI".equalsIgnoreCase(columnKey);
                boolean isUnique = "UNI".equalsIgnoreCase(columnKey);
                boolean isNotNull = "NO".equalsIgnoreCase(isNullable);
                boolean isAutoIncrement = extra != null && extra.contains("auto_increment");
                boolean isGenerated = generationExpression != null && !generationExpression.isEmpty();
                boolean isBinary = collationName != null && collationName.toLowerCase().contains("_bin");
                boolean isUnsigned = columnType.toLowerCase().contains("unsigned");
                boolean isZeroFill = columnType.toLowerCase().contains("zerofill");

                columns.add(new ColumnInfo(
                        columnName, columnType, isPrimaryKey, isUnique, isNotNull,
                        isAutoIncrement, isGenerated, isBinary, isUnsigned, isZeroFill, columnDefault
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return columns;
    }
    @Value("${backup.dir.path:${user.home}/Backup_DMP}")
    private String backupDirPath;

    @Override
    public ResponseEntity<?> getAllTablesFromDatabase(String id, String ip) {
        final String content = "Get all tables from database";
        try {
            Optional<DataSourceInte> optionalDataSource = dataSourceInteRepository.findById(Long.valueOf(id));
            if (!optionalDataSource.isPresent()) {
                return ResponseEntity.badRequest()
                        .body(new MessageResponse(Status.FAIL, "Id not found", true, false));
            }

            List<TableResponseDto> tableList = new ArrayList<>();
            Map<String, Long> tableNameToIdMap = new HashMap<>();
            long tableIdCounter = 1;

            String jdbcUrl = String.valueOf(dataSourceInteRepository.findUrlById(Long.valueOf(id)));
            String username = String.valueOf(dataSourceInteRepository.findUsernameById(Long.valueOf(id)));
            String password = String.valueOf(dataSourceInteRepository.findPasswordById(Long.valueOf(id)));

            if (jdbcUrl == null || username == null || password == null) {
                throw new RuntimeException("Không tìm thấy thông tin datasource với id: " + id);
            }

            String catalogName = jdbcUrl.substring(jdbcUrl.lastIndexOf("/") + 1);

            try (Connection connection = DriverManager.getConnection(jdbcUrl, username, password)) {
                DatabaseMetaData metaData = connection.getMetaData();

                ResultSet tables = metaData.getTables(catalogName, null, "%", new String[]{"TABLE"});
                while (tables.next()) {
                    String tableName = tables.getString("TABLE_NAME");
                    TableResponseDto table = new TableResponseDto();
                    table.setTableId(tableIdCounter);
                    table.setTableName(tableName);
                    table.setDescription("");

                    tableList.add(table);
                    tableNameToIdMap.put(tableName, tableIdCounter++);
                }

                Set<String> processedRelationships = new HashSet<>();

                for (TableResponseDto table : tableList) {
                    List<RelationshipDto> relationships = new ArrayList<>();

                    ResultSet importedKeys = metaData.getImportedKeys(catalogName, null, table.getTableName());
                    while (importedKeys.next()) {
                        String sourceTable = importedKeys.getString("FKTABLE_NAME");
                        String targetTable = importedKeys.getString("PKTABLE_NAME");
                        String sourceField = importedKeys.getString("FKCOLUMN_NAME");
                        String targetField = importedKeys.getString("PKCOLUMN_NAME");

                        String key = sourceTable + ":" + sourceField + "->" + targetTable + ":" + targetField;
                        if (processedRelationships.contains(key)) continue;
                        processedRelationships.add(key);

                        RelationshipDto rel = new RelationshipDto();
                        rel.setSourceTableId(String.valueOf(tableNameToIdMap.get(sourceTable)));
                        rel.setTargetTableId(String.valueOf(tableNameToIdMap.get(targetTable)));
                        rel.setSourceField(sourceField);
                        rel.setTargetField(targetField);

                        boolean isUniqueOrPk = false;
                        try (ResultSet pk = metaData.getPrimaryKeys(catalogName, null, sourceTable)) {
                            while (pk.next()) {
                                if (sourceField.equalsIgnoreCase(pk.getString("COLUMN_NAME"))) {
                                    isUniqueOrPk = true;
                                    break;
                                }
                            }
                        }
                        if (!isUniqueOrPk) {
                            try (ResultSet idx = metaData.getIndexInfo(catalogName, null, sourceTable, true, false)) {
                                while (idx.next()) {
                                    String colName = idx.getString("COLUMN_NAME");
                                    if (sourceField.equalsIgnoreCase(colName)) {
                                        isUniqueOrPk = true;
                                        break;
                                    }
                                }
                            }
                        }

                        rel.setRelationshipType(isUniqueOrPk ? "OneToOne" : "ManyToOne");
                        relationships.add(rel);
                    }

                    ResultSet exportedKeys = metaData.getExportedKeys(catalogName, null, table.getTableName());
                    while (exportedKeys.next()) {
                        String sourceTable = exportedKeys.getString("PKTABLE_NAME");
                        String targetTable = exportedKeys.getString("FKTABLE_NAME");
                        String sourceField = exportedKeys.getString("PKCOLUMN_NAME");
                        String targetField = exportedKeys.getString("FKCOLUMN_NAME");

                        String key = sourceTable + ":" + sourceField + "->" + targetTable + ":" + targetField;
                        if (processedRelationships.contains(key)) continue;
                        processedRelationships.add(key);

                        RelationshipDto rel = new RelationshipDto();
                        rel.setSourceTableId(String.valueOf(tableNameToIdMap.get(sourceTable)));
                        rel.setTargetTableId(String.valueOf(tableNameToIdMap.get(targetTable)));
                        rel.setSourceField(sourceField);
                        rel.setTargetField(targetField);
                        rel.setRelationshipType("OneToMany");

                        relationships.add(rel);
                    }

                    table.setRelationships(relationships);
                }

                for (TableResponseDto table : tableList) {
                    String tableName = table.getTableName();
                    List<String> fkTables = new ArrayList<>();

                    try (ResultSet fk = metaData.getImportedKeys(catalogName, null, tableName)) {
                        while (fk.next()) {
                            fkTables.add(fk.getString("PKTABLE_NAME"));
                        }
                    }

                    if (fkTables.size() == 2) {
                        String tableA = fkTables.get(0);
                        String tableB = fkTables.get(1);

                        RelationshipDto rel = new RelationshipDto();
                        rel.setSourceTableId(String.valueOf(tableNameToIdMap.get(tableA)));
                        rel.setTargetTableId(String.valueOf(tableNameToIdMap.get(tableB)));
                        rel.setRelationshipType("ManyToMany");

                        tableList.stream()
                                .filter(t -> t.getTableName().equals(tableA) || t.getTableName().equals(tableB))
                                .forEach(t -> t.getRelationships().add(rel));
                    }
                }

            } catch (SQLException e) {
                e.printStackTrace();
            }
            return ResponseHelper.getResponses(tableList, tableList.size(), 1, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

    @Override
    public ResponseEntity<?> getListTable(String tablename, String resourceId, String ip) {
        final String content = "Get list columns of table";
        try {
            if (tablename == null || resourceId == null) {
                throw new IllegalArgumentException("tableId và schemaId không được null");
            }

            Optional<DataSourceInte> optionalDataSource = dataSourceInteRepository.findById(Long.valueOf(resourceId));
            if (!optionalDataSource.isPresent()) {
                throw new RuntimeException("Không tìm thấy schema với id: " + resourceId);
            }

            DataSourceInte dataSource = optionalDataSource.get();
            String jdbcUrl = dataSource.getUrl();
            String username = dataSource.getUsername();
            String password = dataSource.getPassword();

            if (jdbcUrl == null || username == null || password == null) {
                throw new RuntimeException("Thông tin datasource không đầy đủ cho schemaId: " + resourceId);
            }

            String catalogName = jdbcUrl.substring(jdbcUrl.lastIndexOf("/") + 1);
            List<ColumnMetadataDto> columns = new ArrayList<>();

            try (Connection connection = DriverManager.getConnection(jdbcUrl, username, password)) {
                DatabaseMetaData metaData = connection.getMetaData();

                String tableName = null;
                try (ResultSet tablesRs = metaData.getTables(catalogName, null, "%", new String[]{"TABLE"})) {
                    while (tablesRs.next()) {
                        String currentTableName = tablesRs.getString("TABLE_NAME");
                        if (tablename.equals(currentTableName)) {
                            tableName = currentTableName;
                            break;
                        }
                    }
                }

                if (tableName == null) {
                    throw new RuntimeException("Không tìm thấy bảng: " + tablename);
                }

                try (ResultSet colRs = metaData.getColumns(catalogName, null, tableName, null)) {
                    int order = 1;
                    while (colRs.next()) {
                        ColumnMetadataDto dto = new ColumnMetadataDto();
                        dto.setFieldName(colRs.getString("COLUMN_NAME"));
                        dto.setDescription(colRs.getString("REMARKS") != null ? colRs.getString("REMARKS") : "");
                        dto.setDatatype(colRs.getString("TYPE_NAME"));
                        dto.setOrder(order++);
                        dto.setHasIndex(0);
                        dto.setIsRequire(colRs.getInt("NULLABLE") == DatabaseMetaData.columnNoNulls ? 1 : 0);
                        dto.setDisplayName(colRs.getString("COLUMN_NAME"));
                        dto.setFormatType("Text");
                        dto.setIsPrimaryKey(0);
                        columns.add(dto);
                    }
                }

                try (ResultSet pkRs = metaData.getPrimaryKeys(catalogName, null, tableName)) {
                    while (pkRs.next()) {
                        String pkCol = pkRs.getString("COLUMN_NAME");
                        columns.stream()
                                .filter(col -> col.getFieldName().equalsIgnoreCase(pkCol))
                                .forEach(col -> col.setIsPrimaryKey(1));
                    }
                }

                try (ResultSet indexRs = metaData.getIndexInfo(catalogName, null, tableName, false, false)) {
                    while (indexRs.next()) {
                        String indexCol = indexRs.getString("COLUMN_NAME");
                        if (indexCol != null) {
                            columns.stream()
                                    .filter(col -> col.getFieldName().equalsIgnoreCase(indexCol))
                                    .forEach(col -> col.setHasIndex(1));
                        }
                    }
                }
            }

            // Trả về giống searchPatients
            return ResponseHelper.getResponses(columns, columns.size(), 1, HttpStatus.OK);

        } catch (Exception e) {
            logger.error("Get list table error: {}", e.getMessage(), e);
            return ResponseEntity.badRequest()
                    .body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

    @Override
    public Resource exportSqlFile(Long dataSourceId) throws Exception {
        logger.info("Bắt đầu export schema với datasource: {}", dataSourceId);

        DataSourceInte dataSourceInte = dataSourceInteRepository.findById(dataSourceId)
                .orElseThrow(() -> new RuntimeException("DataSource không tồn tại với ID: " + dataSourceId));
        String schemaName = getDbNameFromJdbcUrl(dataSourceInte.getUrl());

        String jdbcUrl = dataSourceInte.getUrl()
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
        logger.info("Tạo JDBC URL thành công: {}", jdbcUrl);

        String username = dataSourceInte.getUsername();
        String password = dataSourceInte.getPassword();

        try (Connection conn = getConnection(jdbcUrl, username, password);
             Statement stmt = conn.createStatement()) {
            logger.info("Kết nối tới database thành công.");

            // ✅ Tạo thư mục backup
            Path backupDir = Paths.get(backupDirPath);
            if (!Files.exists(backupDir)) {
                Files.createDirectories(backupDir);
                logger.info("Đã tạo thư mục backup: {}", backupDir.toAbsolutePath());
            }

            // ✅ Tạo file backup trong thư mục này
            Path savePath = backupDir.resolve("export_schema_" + schemaName + "_" + System.currentTimeMillis() + ".sql");
            File exportFile = savePath.toFile();
            logger.info("Tạo file backup: {}", exportFile.getAbsolutePath());



            try (PrintWriter writer = new PrintWriter(exportFile)) {
                writer.println("-- Dump schema: " + schemaName);
                writer.println("-- URL: " + dataSourceInte.getUrl());
                writer.println("-- Exported at: " + LocalDate.now());
                writer.println();

                ResultSet tablesRs = stmt.executeQuery("SHOW TABLES");
                List<String> tables = new ArrayList<>();
                while (tablesRs.next()) {
                    tables.add(tablesRs.getString(1));
                }

                Map<String, Set<String>> dependencies = buildDependencyGraph(conn, schemaName);
                List<String> sortedTables;
                try {
                    sortedTables = topoSortTables(tables, dependencies);
                } catch (IllegalStateException ex) {
                    logger.warn("Vòng lặp phụ thuộc phát hiện, sẽ dùng danh sách bảng ban đầu.");
                    sortedTables = tables;
                }

                List<String> fkStatements = new ArrayList<>();

                for (String table : sortedTables) {
                    writer.println("-- Table structure for `" + table + "`");
                    ResultSet createRs = stmt.executeQuery("SHOW CREATE TABLE `" + table + "`");
                    if (createRs.next()) {
                        String createStmt = createRs.getString(2);
                        createStmt = createStmt.replace("utf8mb4_0900_ai_ci", "utf8mb4_unicode_ci");
                        StringBuilder fkBuffer = new StringBuilder();

                        String[] lines = createStmt.split("\n");
                        List<String> filteredLines = new ArrayList<>();
                        for (String line : lines) {
                            if (line.contains("FOREIGN KEY")) {
                                fkBuffer.append("ALTER TABLE `").append(table).append("` ADD ")
                                        .append(line.trim().replaceAll(",?$", ""))
                                        .append(";");
                                fkStatements.add(fkBuffer.toString());
                                fkBuffer.setLength(0);
                            } else {
                                filteredLines.add(line);
                            }
                        }

                        // Xoá dấu phẩy ở dòng cuối cùng trước khối ENGINE nếu cần
                        int engineIndex = -1;
                        for (int i = 0; i < filteredLines.size(); i++) {
                            if (filteredLines.get(i).matches("\\s*\\)\\s+ENGINE.*")) {
                                engineIndex = i;
                                break;
                            }
                        }
                        if (engineIndex > 0) {
                            String previousLine = filteredLines.get(engineIndex - 1);
                            logger.debug("Dòng trước ENGINE trước xử lý: [{}]", previousLine);
                            filteredLines.set(engineIndex - 1, previousLine.replaceAll(",\\s*$", ""));
                            logger.debug("Dòng trước ENGINE sau xử lý: [{}]", filteredLines.get(engineIndex - 1));
                        }

                        logger.debug("CREATE TABLE sau khi lọc cho bảng {}:\n{}", table, String.join("\n", filteredLines));
                        writer.println(String.join("\n", filteredLines) + ";\n");
                        writer.flush();
                    }

                    writer.println("-- Dumping data for table `" + table + "`");
                    ResultSet dataRs = stmt.executeQuery("SELECT * FROM `" + table + "`");
                    ResultSetMetaData meta = dataRs.getMetaData();
                    int columnCount = meta.getColumnCount();

                    int batchSize = 5000;
                    int currentCount = 0;

                    StringBuilder insertBuilder = new StringBuilder();

                    while (dataRs.next()) {
                        if (currentCount == 0) {
                            insertBuilder.append("INSERT INTO `").append(table).append("` VALUES ");
                        } else {
                            insertBuilder.append(",\n");
                        }

                        insertBuilder.append("(");
                        for (int i = 1; i <= columnCount; i++) {
                            Object value = dataRs.getObject(i);
                            if (value == null) {
                                insertBuilder.append("NULL");
                            } else if (value instanceof Boolean) {
                                insertBuilder.append(((Boolean) value) ? 1 : 0);
                            } else {
                                String val = value.toString().replace("'", "''");
                                insertBuilder.append("'").append(val).append("'");
                            }
                            if (i < columnCount) insertBuilder.append(", ");
                        }
                        insertBuilder.append(")");

                        currentCount++;

                        if (currentCount == batchSize) {
                            insertBuilder.append(";");
                            writer.println(insertBuilder.toString());
                            insertBuilder.setLength(0); // clear builder
                            currentCount = 0;
                        }
                    }

                    // Nếu còn dư chưa ghi
                    if (currentCount > 0) {
                        insertBuilder.append(";");
                        writer.println(insertBuilder.toString());
                    }


                    writer.println();
                }

                writer.println("-- Add foreign key constraints");
                for (String fk : fkStatements) {
                    writer.println(fk);
                }

                ExportedDatabaseInfo exportedInfo = new ExportedDatabaseInfo();
                exportedInfo.setDatabaseType(dataSourceInte.getType());
                exportedInfo.setDataSource(dataSourceInte);
                exportedInfo.setDataSourceId(dataSourceInte.getId());
                exportedInfo.setDatabaseTypeName(dataSourceInte.getEngine());
                exportedInfo.setConnectionString(jdbcUrl);
                exportedInfo.setDateBackup(LocalDateTime.now());
                exportedInfo.setFilePath(exportFile.getAbsolutePath());
                exportedInfo.setFileName(exportFile.getName());
                exportedInfo.setSize(Files.size(exportFile.toPath()) / 1024 + " KB");

                exportedDatabaseInfoRepository.save(exportedInfo);
                logger.info("Đã lưu thông tin backup vào bảng exported_database_info.");

                logger.info("Export schema '{}' hoàn tất.", schemaName);
                return new FileSystemResource(exportFile);
            }

        } catch (Exception ex) {
            logger.error("Lỗi khi export schema '{}': {}", schemaName, ex.getMessage(), ex);
            throw ex;
        }
    }

    private Map<String, Set<String>> buildDependencyGraph(Connection conn, String schemaName) throws SQLException {
        Map<String, Set<String>> dependencies = new HashMap<>();

        String sql =
                "SELECT TABLE_NAME, REFERENCED_TABLE_NAME " +
                        "FROM information_schema.KEY_COLUMN_USAGE " +
                        "WHERE TABLE_SCHEMA = ? AND REFERENCED_TABLE_NAME IS NOT NULL";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, schemaName);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String table = rs.getString("TABLE_NAME");
                String referenced = rs.getString("REFERENCED_TABLE_NAME");
                dependencies.computeIfAbsent(table, k -> new HashSet<>()).add(referenced);
            }
        }

        return dependencies;
    }

    private List<String> topoSortTables(List<String> allTables, Map<String, Set<String>> dependencies) {
        Map<String, Integer> indegree = new HashMap<>();
        Map<String, Set<String>> adj = new HashMap<>();

        for (String table : allTables) {
            indegree.put(table, 0);
        }

        for (Map.Entry<String, Set<String>> entry : dependencies.entrySet()) {
            String from = entry.getKey();
            for (String to : entry.getValue()) {
                adj.computeIfAbsent(to, k -> new HashSet<>()).add(from);
                indegree.put(from, indegree.get(from) + 1);
            }
        }

        Queue<String> queue = new LinkedList<>();
        for (Map.Entry<String, Integer> entry : indegree.entrySet()) {
            if (entry.getValue() == 0) queue.add(entry.getKey());
        }

        List<String> result = new ArrayList<>();
        while (!queue.isEmpty()) {
            String table = queue.poll();
            result.add(table);
            for (String dependent : adj.getOrDefault(table, new HashSet<>())) {
                indegree.put(dependent, indegree.get(dependent) - 1);
                if (indegree.get(dependent) == 0) {
                    queue.add(dependent);
                }
            }
        }

        if (result.size() != allTables.size()) {
            throw new IllegalStateException("Phát hiện vòng lặp trong dependency giữa các bảng.");
        }

        return result;
    }

//    @Transactional
//    @Override
//    public void importSqlFile(Long dataSourceId, MultipartFile sqlFile) throws Exception {
//        logger.info("Bắt đầu import schema với dataSourceId: {}", dataSourceId);
//
//        // Validate file trước khi xử lý
//        validateSqlFile(sqlFile);
//
//        // Lấy thông tin schema
////        String catalogId = schemaRepository.getCatalogId(dataSourceId);
////        String schemaName = schemaRepository.getSchemaName(dataSourceId);
////        Catalog catalog = catalogRepository.findById(catalogId)
////                .orElseThrow(() -> new RuntimeException("Catalog không tồn tại: " + catalogId));
//        DataSourceInte dataSourceInte = dataSourceInteRepository.findById(dataSourceId)
//                .orElseThrow(() -> new RuntimeException("DataSource không tồn tại với ID: " + dataSourceId));
//
//        // Tạo JDBC URL
//        String jdbcUrl = buildJdbcUrl(dataSourceInte);
//        logger.info("JDBC URL: {}", jdbcUrl);
//
//        try (Connection conn = DriverManager.getConnection(
//                jdbcUrl, dataSourceInte.getUsername(), dataSourceInte.getPassword())) {
//
//            conn.setAutoCommit(false);
//            logger.info("Kết nối database thành công. Bắt đầu import...");
//
//            // Tối ưu hóa cài đặt MySQL
//            optimizeDatabaseSettings(conn);
//
//            // Đọc và thực thi file SQL
//            executeSqlFile(conn, sqlFile, getDbNameFromJdbcUrl(dataSourceInte.getUrl()));
//
//            conn.commit();
//            logger.info("Import thành công!");
//        } catch (Exception e) {
//            logger.error("Lỗi import SQL", e);
//            throw new RuntimeException("Lỗi khi import SQL: " + e.getMessage(), e);
//        } finally {
//            enableForeignKeyChecks(dataSourceId);
//        }
//    }
    @Transactional
    @Override
    public void importSqlFile(Long dataSourceId, Long backupId) throws Exception {
        logger.info("Bắt đầu import schema với dataSourceId: {} và backupId: {}", dataSourceId, backupId);

        // 1. Lấy thông tin bản backup
        ExportedDatabaseInfo exportedInfo = exportedDatabaseInfoRepository.findById(backupId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy backup với id: " + backupId));

        // 2. Kiểm tra xem backup này có thuộc dataSourceId được truyền vào không
        if (!exportedInfo.getDataSource().getId().equals(dataSourceId)) {
            throw new RuntimeException("Backup không thuộc về DataSourceId: " + dataSourceId);
        }

        // 3. Lấy file backup
        File sqlFile = new File(exportedInfo.getFilePath());
        if (!sqlFile.exists()) {
            throw new RuntimeException("File backup không tồn tại: " + sqlFile.getAbsolutePath());
        }
        validateSqlFile(sqlFile);

        // 4. Lấy thông tin kết nối datasource
        DataSourceInte dataSourceInte = dataSourceInteRepository.findById(dataSourceId)
                .orElseThrow(() -> new RuntimeException("DataSource không tồn tại với ID: " + dataSourceId));

        String jdbcUrl = buildJdbcUrl(dataSourceInte);
        logger.info("JDBC URL: {}", jdbcUrl);

        try (Connection conn = DriverManager.getConnection(
                jdbcUrl, dataSourceInte.getUsername(), dataSourceInte.getPassword())) {

            conn.setAutoCommit(false);
            logger.info("Kết nối database thành công. Xóa toàn bộ dữ liệu cũ...");

            // 5. Drop toàn bộ schema cũ
            dropAllObjectsInDatabase(conn, getDbNameFromJdbcUrl(dataSourceInte.getUrl()));

            logger.info("Bắt đầu import dữ liệu từ file backup...");
            optimizeDatabaseSettings(conn);

            // 6. Import từ file backup
            executeSqlFile(conn, sqlFile, getDbNameFromJdbcUrl(dataSourceInte.getUrl()));

            conn.commit();
            logger.info("Import thành công!");
        } catch (Exception e) {
            logger.error("Lỗi import SQL", e);
            throw new RuntimeException("Lỗi khi import SQL: " + e.getMessage(), e);
        } finally {
            enableForeignKeyChecks(dataSourceId);
        }
    }

    private void dropAllObjectsInDatabase(Connection conn, String dbName) throws SQLException {
        List<String> tables = new ArrayList<>();

        // 1. Lấy danh sách bảng trước
        try (Statement stmt = conn.createStatement();
             ResultSet rsTables = stmt.executeQuery(
                     "SELECT table_name FROM information_schema.tables WHERE table_schema = '" + dbName + "'")) {
            while (rsTables.next()) {
                tables.add(rsTables.getString(1));
            }
        }

        // 2. Tắt foreign key check
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("SET FOREIGN_KEY_CHECKS=0");
        }

        // 3. Xóa từng bảng
        for (String tableName : tables) {
            try (Statement dropStmt = conn.createStatement()) {
                dropStmt.executeUpdate("DROP TABLE IF EXISTS `" + tableName + "`");
                logger.info("Dropped table: {}", tableName);
            }
        }

        // 4. Bật lại foreign key check
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("SET FOREIGN_KEY_CHECKS=1");
        }
    }



    private static final Pattern CREATE_TABLE_PATTERN = Pattern.compile(
            "CREATE\\s+TABLE\\s+(?:IF\\s+NOT\\s+EXISTS\\s+)?`?(\\w+)`?",
            Pattern.CASE_INSENSITIVE
    );

    private void enableForeignKeyChecks(Long dataSourceId) {
        try {
//            String catalogId = schemaRepository.getCatalogId(schemaId);
//            String schemaName = schemaRepository.getSchemaName(schemaId);
//            Catalog catalog = catalogRepository.findById(catalogId).orElseThrow(() -> new RuntimeException("Catalog không tồn tại: " + catalogId));

            DataSourceInte dataSourceInte = dataSourceInteRepository.findById(dataSourceId)
                    .orElseThrow(() -> new RuntimeException("DataSource không tồn tại với ID: " + dataSourceId));
            String jdbcUrl = buildJdbcUrl(dataSourceInte);

            try (Connection conn = DriverManager.getConnection(
                    jdbcUrl, dataSourceInte.getUsername(), dataSourceInte.getPassword());
                 Statement stmt = conn.createStatement()) {

                stmt.execute("SET FOREIGN_KEY_CHECKS=1");
                logger.info("Đã bật kiểm tra khóa ngoại cho schema: {}", getDbNameFromJdbcUrl(dataSourceInte.getUrl()));
            }
        } catch (Exception ex) {
            logger.error("Không thể bật FOREIGN_KEY_CHECKS: {}", ex.getMessage());
        }
    }

    private void validateSqlFile(MultipartFile sqlFile) throws Exception {
        if (sqlFile.isEmpty()) {
            throw new IllegalArgumentException("File SQL trống");
        }

        String contentType = sqlFile.getContentType();
        if (contentType == null || !contentType.equals("application/sql")) {
            logger.warn("File không phải loại SQL: {}", contentType);
        }

        // Kiểm tra kích thước file
        long maxSize = 100 * 1024 * 1024; // 100MB
        if (sqlFile.getSize() > maxSize) {
            throw new IllegalArgumentException("File quá lớn. Kích thước tối đa: 100MB");
        }
    }

    private void validateSqlFile(File sqlFile) throws Exception {
        if (!sqlFile.exists() || sqlFile.length() == 0) {
            throw new IllegalArgumentException("File SQL không tồn tại hoặc trống");
        }

        if (!sqlFile.getName().toLowerCase().endsWith(".sql")) {
            throw new IllegalArgumentException("File không có định dạng .sql");
        }

        // Kiểm tra kích thước file (100MB)
        long maxSize = 100L * 1024 * 1024;
        if (sqlFile.length() > maxSize) {
            throw new IllegalArgumentException("File quá lớn. Kích thước tối đa: 100MB");
        }
    }



    private String buildJdbcUrl(DataSourceInte dataSourceInte) {
        return dataSourceInte.getUrl()
                + "?useSSL=false"
                + "&allowPublicKeyRetrieval=true"
                + "&serverTimezone=UTC"
                + "&allowMultiQueries=true"
                + "&characterEncoding=UTF-8"
                + "&rewriteBatchedStatements=true";
    }

    private void optimizeDatabaseSettings(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("SET FOREIGN_KEY_CHECKS=0");
            stmt.execute("SET UNIQUE_CHECKS=0");
            stmt.execute("SET AUTOCOMMIT=0");
            stmt.execute("SET SQL_MODE='NO_AUTO_VALUE_ON_ZERO'");
            stmt.execute("SET NAMES utf8mb4 COLLATE utf8mb4_unicode_ci");
            logger.info("Đã tối ưu cài đặt database");
        }
    }

    private void executeSqlFile(Connection conn, MultipartFile sqlFile, String schemaName)
            throws Exception {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(sqlFile.getInputStream(), StandardCharsets.UTF_8))) {

            StringBuilder sqlBuilder = new StringBuilder();
            String line;
            int lineCount = 0;
            int totalCommands = 0;
            Set<String> createdTables = new HashSet<>();

            // Thêm flag để theo dõi trạng thái parsing
            boolean inMultiLineComment = false;
            boolean inSingleQuote = false;

            while ((line = reader.readLine()) != null) {
                lineCount++;

                // Xử lý comment và quote state
                line = processLineWithQuoteState(line, inMultiLineComment, inSingleQuote);

                // Bỏ qua comment và dòng trống
                if (shouldSkipLine(line)) continue;

                sqlBuilder.append(line);

                // Kết thúc câu lệnh khi gặp ; (chỉ khi không trong quote)
                if (line.endsWith(";") && !isInQuotes(sqlBuilder.toString())) {
                    String sql = sqlBuilder.toString().trim();
                    sqlBuilder.setLength(0);

                    try {
                        // Xử lý lệnh đặc biệt với validation tốt hơn
                        sql = preprocessSqlSafely(sql, createdTables);

                        // Validate SQL trước khi thực thi
                        if (isValidSql(sql)) {
                            executeSingleSqlSafely(conn, sql);
                            totalCommands++;

                            // Commit định kỳ
                            if (totalCommands % 50 == 0) { // Giảm batch size
                                conn.commit();
                                logger.debug("Đã commit {} lệnh tại dòng {}", totalCommands, lineCount);
                            }

                            trackCreatedTables(sql, createdTables);
                        } else {
                            logger.warn("Bỏ qua SQL không hợp lệ tại dòng {}: {}",
                                    lineCount, sql.substring(0, Math.min(100, sql.length())));
                        }

                    } catch (SQLException e) {
                        handleSqlErrorImproved(conn, sql, lineCount, e, createdTables);
                    }
                } else {
                    sqlBuilder.append("\n");
                }
            }

            // Xử lý lệnh cuối cùng
            if (sqlBuilder.length() > 0) {
                String sql = sqlBuilder.toString().trim();
                if (isValidSql(sql)) {
                    executeSingleSqlSafely(conn, sql);
                }
            }

            logger.info("Đã thực thi {} lệnh SQL từ {} dòng", totalCommands, lineCount);
        }
    }

    private void executeSqlFile(Connection conn, File sqlFile, String schemaName) throws Exception {
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(sqlFile), StandardCharsets.UTF_8))) {

            StringBuilder sqlBuilder = new StringBuilder();
            String line;
            int lineCount = 0;
            int totalCommands = 0;
            Set<String> createdTables = new HashSet<>();

            boolean inMultiLineComment = false;
            boolean inSingleQuote = false;

            while ((line = reader.readLine()) != null) {
                lineCount++;

                // Xử lý comment và quote state
                line = processLineWithQuoteState(line, inMultiLineComment, inSingleQuote);

                // Bỏ qua comment và dòng trống
                if (shouldSkipLine(line)) continue;

                sqlBuilder.append(line);

                // Kết thúc câu lệnh khi gặp ; (chỉ khi không trong quote)
                if (line.endsWith(";") && !isInQuotes(sqlBuilder.toString())) {
                    String sql = sqlBuilder.toString().trim();
                    sqlBuilder.setLength(0);

                    try {
                        // Tiền xử lý câu lệnh và validate
                        sql = preprocessSqlSafely(sql, createdTables);

                        if (isValidSql(sql)) {
                            executeSingleSqlSafely(conn, sql);
                            totalCommands++;

                            // Commit định kỳ để tránh transaction quá lớn
                            if (totalCommands % 50 == 0) {
                                conn.commit();
                                logger.debug("Đã commit {} lệnh tại dòng {}", totalCommands, lineCount);
                            }

                            trackCreatedTables(sql, createdTables);
                        } else {
                            logger.warn("Bỏ qua SQL không hợp lệ tại dòng {}: {}",
                                    lineCount, sql.substring(0, Math.min(100, sql.length())));
                        }

                    } catch (SQLException e) {
                        handleSqlErrorImproved(conn, sql, lineCount, e, createdTables);
                    }
                } else {
                    sqlBuilder.append("\n");
                }
            }

            // Xử lý câu lệnh cuối cùng
            if (sqlBuilder.length() > 0) {
                String sql = sqlBuilder.toString().trim();
                if (isValidSql(sql)) {
                    executeSingleSqlSafely(conn, sql);
                }
            }

            logger.info("Đã thực thi {} lệnh SQL từ {} dòng", totalCommands, lineCount);
        }
    }


    private String processLineWithQuoteState(String line, boolean inMultiLineComment, boolean inSingleQuote) {
        // Xử lý multi-line comment
        if (line.contains("/*") && !inSingleQuote) {
            inMultiLineComment = true;
        }
        if (line.contains("*/") && inMultiLineComment) {
            inMultiLineComment = false;
            return ""; // Bỏ qua dòng comment
        }
        if (inMultiLineComment) {
            return "";
        }

        return line.trim();
    }

    private boolean isInQuotes(String sql) {
        boolean inQuotes = false;
        char prevChar = 0;

        for (char c : sql.toCharArray()) {
            if (c == '\'' && prevChar != '\\') {
                inQuotes = !inQuotes;
            }
            prevChar = c;
        }

        return inQuotes;
    }

    private boolean isValidSql(String sql) {
        if (sql == null || sql.trim().isEmpty()) {
            return false;
        }

        // Kiểm tra SQL cơ bản
        String sqlUpper = sql.toUpperCase().trim();
        return sqlUpper.startsWith("CREATE") ||
                sqlUpper.startsWith("INSERT") ||
                sqlUpper.startsWith("UPDATE") ||
                sqlUpper.startsWith("DELETE") ||
                sqlUpper.startsWith("ALTER") ||
                sqlUpper.startsWith("DROP") ||
                sqlUpper.startsWith("SET");
    }

    private String preprocessSqlSafely(String sql, Set<String> createdTables) {
        try {
            // Xử lý escape characters an toàn hơn
            sql = fixEscapeCharacters(sql);

            // Xử lý CREATE TABLE
            sql = handleCreateTableStatement(sql, createdTables);

            // Xử lý INSERT VALUES với validation
            sql = handleInsertStatement(sql);

            return sql;
        } catch (Exception e) {
            logger.warn("Lỗi khi preprocess SQL, sử dụng SQL gốc: {}", e.getMessage());
            return sql;
        }
    }

    private String fixEscapeCharacters(String sql) {
        // Chỉ fix những escape characters cần thiết
        return sql
                .replace("\\n", "\n")
                .replace("\\r", "\r")
                .replace("\\t", "\t")
                .replace("\\0", "\0");
        // Không thay đổi \' và \" vì có thể là escape hợp lệ
    }

    private String handleCreateTableStatement(String sql, Set<String> createdTables) {
        Matcher createTableMatcher = CREATE_TABLE_PATTERN.matcher(sql);
        if (createTableMatcher.find()) {
            String tableName = createTableMatcher.group(1).toLowerCase();
            if (!createdTables.contains(tableName)) {
                // Thêm IF NOT EXISTS để tránh lỗi duplicate
                sql = sql.replaceFirst("CREATE TABLE", "CREATE TABLE IF NOT EXISTS");
            }
        }
        return sql;
    }

    private String handleInsertStatement(String sql) {
        if (!sql.toUpperCase().trim().startsWith("INSERT")) {
            return sql;
        }

        // Kiểm tra và sửa lỗi quote trong INSERT VALUES
        return fixQuotesInInsertValues(sql);
    }

    private String fixQuotesInInsertValues(String sql) {
        // Pattern để tìm VALUES section
        Pattern valuesPattern = Pattern.compile("VALUES\\s*(.+)$", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
        Matcher matcher = valuesPattern.matcher(sql);

        if (matcher.find()) {
            String valuesSection = matcher.group(1);
            String fixedValues = validateAndFixQuotes(valuesSection);
            return sql.substring(0, matcher.start(1)) + fixedValues;
        }

        return sql;
    }

    private String validateAndFixQuotes(String valuesSection) {
        StringBuilder result = new StringBuilder();
        boolean inQuotes = false;
        char prevChar = 0;

        for (int i = 0; i < valuesSection.length(); i++) {
            char c = valuesSection.charAt(i);

            // Xử lý single quote
            if (c == '\'') {
                if (prevChar == '\\') {
                    // Escaped quote - giữ nguyên
                    result.append(c);
                } else if (inQuotes) {
                    // Kết thúc quote
                    inQuotes = false;
                    result.append(c);
                } else {
                    // Bắt đầu quote
                    inQuotes = true;
                    result.append(c);
                }
            } else {
                result.append(c);
            }

            prevChar = c;
        }

        // Nếu quote không được đóng, thêm quote cuối
        if (inQuotes) {
            result.append('\'');
            logger.warn("Đã thêm quote đóng cho VALUES section");
        }

        return result.toString();
    }

    private void executeSingleSqlSafely(Connection conn, String sql) throws SQLException {
        // Xử lý INSERT với nhiều VALUES
        if (sql.toUpperCase().trim().startsWith("INSERT") &&
                sql.contains("VALUES") &&
                countOccurrences(sql, "),(") > 3) { // Giảm threshold

            executeInsertInBatchesSafely(conn, sql);
        } else {
            // Thực thi bình thường với timeout
            executeWithTimeout(conn, sql);
        }
    }

    private void executeWithTimeout(Connection conn, String sql) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.setQueryTimeout(30); // 30 seconds timeout
            stmt.execute(sql);
        }
    }

    private void executeInsertInBatchesSafely(Connection conn, String sql) throws SQLException {
        Pattern insertPattern = Pattern.compile(
                "(INSERT\\s+INTO\\s+`?\\w+`?\\s*(?:\\([^)]+\\))?\\s*VALUES\\s*)(.*)",
                Pattern.CASE_INSENSITIVE | Pattern.DOTALL
        );

        Matcher matcher = insertPattern.matcher(sql);
        if (!matcher.find()) {
            executeWithTimeout(conn, sql);
            return;
        }

        String insertPrefix = matcher.group(1);
        String valuesString = matcher.group(2);

        List<String> valueGroups = splitInsertValuesSafely(valuesString);

        if (valueGroups.isEmpty()) {
            logger.warn("Không thể parse VALUES, thực thi SQL gốc");
            executeWithTimeout(conn, sql);
            return;
        }

        // Thực thi từng batch với size nhỏ hơn
        int batchSize = 25; // Giảm batch size
        for (int i = 0; i < valueGroups.size(); i += batchSize) {
            int end = Math.min(i + batchSize, valueGroups.size());
            List<String> batch = valueGroups.subList(i, end);

            String batchSql = insertPrefix + String.join(",\n", batch);

            try {
                executeWithTimeout(conn, batchSql);
            } catch (SQLException e) {
                logger.warn("Lỗi batch INSERT từ {} đến {}: {}", i, end, e.getMessage());
                // Thử thực thi từng dòng một
                executeSingleValueInsertsSafely(conn, insertPrefix, batch);
            }
        }
    }

    private List<String> splitInsertValuesSafely(String valuesString) {
        List<String> result = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        int parenLevel = 0;
        boolean inQuotes = false;
        char prevChar = 0;

        for (char c : valuesString.toCharArray()) {
            if (c == '\'' && prevChar != '\\') {
                inQuotes = !inQuotes;
            }

            if (!inQuotes) {
                if (c == '(') parenLevel++;
                if (c == ')') parenLevel--;
            }

            current.append(c);

            // Kết thúc một value group
            if (!inQuotes && parenLevel == 0 && c == ')') {
                String value = current.toString().trim();
                if (value.startsWith("(") && value.endsWith(")")) {
                    result.add(value);
                    current.setLength(0);

                    // Bỏ qua dấu phẩy tiếp theo
                    continue;
                }
            }

            prevChar = c;
        }

        // Validate kết quả
        if (result.isEmpty() && current.length() > 0) {
            String value = current.toString().trim();
            if (value.startsWith("(") && value.endsWith(")")) {
                result.add(value);
            }
        }

        return result;
    }

    private void executeSingleValueInsertsSafely(Connection conn, String insertPrefix, List<String> values) {
        int successCount = 0;
        for (String value : values) {
            try {
                String sql = insertPrefix + value;
                executeWithTimeout(conn, sql);
                successCount++;
            } catch (SQLException e) {
                logger.error("Không thể thực thi INSERT: {} - Lỗi: {}",
                        value.substring(0, Math.min(100, value.length())), e.getMessage());
            }
        }
        logger.info("Đã thực thi thành công {}/{} INSERT đơn lẻ", successCount, values.size());
    }

    private void handleSqlErrorImproved(
            Connection conn,
            String sql,
            int lineCount,
            SQLException e,
            Set<String> createdTables) throws Exception {

        logger.error("LỖI SQL tại dòng {}: {}", lineCount, e.getMessage());

        String errorSnippet = sql.length() > 200 ? sql.substring(0, 200) + "..." : sql;
        logger.error("Câu lệnh gây lỗi: {}", errorSnippet);

        String errorMsg = e.getMessage().toLowerCase();

        // Xử lý lỗi table doesn't exist
        if (errorMsg.contains("doesn't exist")) {
            handleMissingTableError(conn, sql, createdTables);
            return;
        }

        // Xử lý lỗi syntax trong INSERT
        if (errorMsg.contains("syntax error") && sql.toUpperCase().startsWith("INSERT")) {
            if (tryFixInsertSyntaxError(conn, sql)) {
                logger.info("Đã sửa và thực thi thành công INSERT có lỗi syntax");
                return;
            }
        }

        // Xử lý lỗi duplicate key
        if (errorMsg.contains("duplicate") || errorMsg.contains("unique")) {
            logger.warn("Bỏ qua lỗi duplicate key tại dòng {}", lineCount);
            return;
        }

        // Bỏ qua các lệnh không quan trọng
        if (isNonCriticalStatement(sql)) {
            logger.warn("Bỏ qua lệnh không quan trọng có lỗi tại dòng {}", lineCount);
            return;
        }

        // Rollback và throw lỗi cho các trường hợp khác
        try {
            conn.rollback();
        } catch (SQLException ex) {
            logger.error("Lỗi khi rollback: {}", ex.getMessage());
        }

        throw new SQLException("Import thất bại tại dòng " + lineCount + ": " + e.getMessage(), e);
    }

    private boolean tryFixInsertSyntaxError(Connection conn, String sql) {
        try {
            // Thử fix các lỗi thường gặp
            String fixedSql = sql;

            // Fix NULL values không được quote
            fixedSql = fixedSql.replaceAll("([^'])NULL([^'])", "'NULL'");

            // Fix empty strings
            fixedSql = fixedSql.replaceAll("''([^,)])", "NULL$1");

            // Fix unescaped quotes
            fixedSql = fixUnescapedQuotes(fixedSql);

            executeWithTimeout(conn, fixedSql);
            return true;
        } catch (Exception e) {
            logger.debug("Không thể fix INSERT syntax error: {}", e.getMessage());
            return false;
        }
    }

    private String fixUnescapedQuotes(String sql) {
        // Tìm và fix các quote không được escape đúng cách
        Pattern pattern = Pattern.compile("'([^']*)'([^',)\\s]+)'");
        Matcher matcher = pattern.matcher(sql);

        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            String replacement = "'" + matcher.group(1) + "\\'" + matcher.group(2) + "'";
            matcher.appendReplacement(result, replacement);
        }
        matcher.appendTail(result);

        return result.toString();
    }

    private boolean shouldSkipLine(String line) {
        return line.isEmpty() ||
                line.startsWith("--") ||
                line.startsWith("/*") ||
                line.startsWith("#") ||
                line.startsWith("LOCK TABLES") ||
                line.startsWith("UNLOCK TABLES");
    }


    private void trackCreatedTables(String sql, Set<String> createdTables) {
        Matcher createTableMatcher = CREATE_TABLE_PATTERN.matcher(sql);
        if (createTableMatcher.find()) {
            String tableName = createTableMatcher.group(1);
            createdTables.add(tableName.toLowerCase());
            logger.debug("Đã tạo bảng: {}", tableName);
        }
    }

    private void executeSingleValueInserts(Connection conn, String insertPrefix, List<String> values) {
        for (String value : values) {
            try {
                String sql = insertPrefix + value;
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute(sql);
                }
            } catch (SQLException e) {
                logger.error("Không thể thực thi INSERT đơn: {} - Lỗi: {}",
                        value.substring(0, Math.min(100, value.length())), e.getMessage());
                // Tiếp tục với các value khác thay vì dừng lại
            }
        }
    }

    private int countOccurrences(String str, String substring) {
        int count = 0;
        int index = 0;
        while ((index = str.indexOf(substring, index)) != -1) {
            count++;
            index += substring.length();
        }
        return count;
    }

    private void handleMissingTableError(
            Connection conn,
            String sql,
            Set<String> createdTables
    ) throws SQLException {
        logger.warn("Phát hiện lỗi bảng không tồn tại");

        // Trích xuất tên bảng
        String tableName = extractTableNameFromSql(sql);
        if (tableName == null) {
            throw new SQLException("Không thể xác định tên bảng");
        }

        // Tạo bảng nếu chưa tồn tại
        if (!createdTables.contains(tableName.toLowerCase())) {
            createTempTable(conn, tableName);
            createdTables.add(tableName.toLowerCase());
        }

        // Thực thi lại lệnh
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            logger.info("Đã thực thi thành công sau khi tạo bảng tạm");
        }
    }

    private void createTempTable(Connection conn, String tableName) throws SQLException {
        String createSQL = "CREATE TABLE IF NOT EXISTS `" + tableName + "` (" +
                "id BIGINT AUTO_INCREMENT PRIMARY KEY," +
                "temp_data TEXT" +
                ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci";

        try (Statement stmt = conn.createStatement()) {
            stmt.execute(createSQL);
            logger.warn("Đã tạo bảng tạm: {}", tableName);
        }
    }

    private String extractTableNameFromSql(String sql) {
        if (sql.toLowerCase().startsWith("insert")) {
            Pattern pattern = Pattern.compile("INSERT\\s+INTO\\s+`?(\\w+)`?", Pattern.CASE_INSENSITIVE);
            Matcher matcher = pattern.matcher(sql);
            if (matcher.find()) return matcher.group(1);
        }
        else if (sql.toLowerCase().startsWith("alter")) {
            Pattern pattern = Pattern.compile("ALTER\\s+TABLE\\s+`?(\\w+)`?", Pattern.CASE_INSENSITIVE);
            Matcher matcher = pattern.matcher(sql);
            if (matcher.find()) return matcher.group(1);
        }
        else if (sql.toLowerCase().contains("from")) {
            Pattern pattern = Pattern.compile("FROM\\s+`?(\\w+)`?", Pattern.CASE_INSENSITIVE);
            Matcher matcher = pattern.matcher(sql);
            if (matcher.find()) return matcher.group(1);
        }
        return null;
    }

    private boolean isNonCriticalStatement(String sql) {
        String sqlUpper = sql.toUpperCase().trim();
        return sqlUpper.startsWith("SET ") ||
                sqlUpper.startsWith("LOCK ") ||
                sqlUpper.startsWith("UNLOCK ") ||
                sqlUpper.startsWith("--") ||
                sqlUpper.startsWith("/*");
    }

    public String getDbNameFromJdbcUrl(String url) {
        if (url == null || !url.contains("/")) {
            return null;
        }
        // Loại bỏ chuỗi query (nếu có) sau dấu ?
        String cleanUrl = url.split("\\?")[0];
        int lastSlashIndex = cleanUrl.lastIndexOf("/");
        if (lastSlashIndex == -1 || lastSlashIndex == cleanUrl.length() - 1) {
            return null;
        }
        return cleanUrl.substring(lastSlashIndex + 1);
    }

    @Override
    public ResponseEntity<?> getlisttable(String id, String ip) {
        String content = "Get all tables from schema";
        List<TableResponseDto> tableList = new ArrayList<>();
        Map<String, Long> tableNameToIdMap = new HashMap<>();
        long tableIdCounter = 1;

        try {
            // 1. Kiểm tra schema tồn tại
            Optional<Schema> schemaOpt = schemaRepository.findById(id);
            if (schemaOpt.isEmpty()) {
                return ResponseHelper.getResponseSearchMess(
                        HttpStatus.BAD_REQUEST,
                        new ResponseMess(0, "Schema not found")
                );
            }
            Schema schema = schemaOpt.get();

            // 2. Lấy thông tin catalog từ schema
            Catalog catalog = schema.getCatalog();
            if (catalog == null) {
                return ResponseHelper.getResponseSearchMess(
                        HttpStatus.BAD_REQUEST,
                        new ResponseMess(0, "Catalog ID not found in schema")
                );
            }

            // 3. Tạo kết nối DB
            String jdbcUrl = "jdbc:mysql://" + catalog.getHost() + ":" + catalog.getPort() + "/" + schema.getName();
            String username = catalog.getUserName();
            String password = catalog.getPassword();

            logger.info("Connecting to DB: {}", jdbcUrl);

            try (Connection connection = DriverManager.getConnection(jdbcUrl, username, password)) {
                DatabaseMetaData metaData = connection.getMetaData();

                // 4. Lấy danh sách bảng
                ResultSet tables = metaData.getTables(schema.getName(), null, "%", new String[]{"TABLE"});
                while (tables.next()) {
                    String tableName = tables.getString("TABLE_NAME");
                    TableResponseDto table = new TableResponseDto();
                    table.setTableId(tableIdCounter);
                    table.setTableName(tableName);
                    table.setDescription("");

                    tableList.add(table);
                    tableNameToIdMap.put(tableName, tableIdCounter++);
                }

                Set<String> processedRelationships = new HashSet<>();

                // 5. Xử lý quan hệ giữa các bảng
                for (TableResponseDto table : tableList) {
                    List<RelationshipDto> relationships = new ArrayList<>();

                    // Quan hệ ManyToOne & OneToOne (foreign keys)
                    ResultSet importedKeys = metaData.getImportedKeys(schema.getName(), null, table.getTableName());
                    while (importedKeys.next()) {
                        String sourceTable = importedKeys.getString("FKTABLE_NAME");
                        String targetTable = importedKeys.getString("PKTABLE_NAME");
                        String sourceField = importedKeys.getString("FKCOLUMN_NAME");
                        String targetField = importedKeys.getString("PKCOLUMN_NAME");

                        String key = sourceTable + ":" + sourceField + "->" + targetTable + ":" + targetField;
                        if (processedRelationships.contains(key)) continue;
                        processedRelationships.add(key);

                        RelationshipDto rel = new RelationshipDto();
                        rel.setSourceTableId(String.valueOf(tableNameToIdMap.get(sourceTable)));
                        rel.setTargetTableId(String.valueOf(tableNameToIdMap.get(targetTable)));
                        rel.setSourceField(sourceField);
                        rel.setTargetField(targetField);

                        // Kiểm tra xem có phải quan hệ OneToOne hay ManyToOne
                        boolean isUniqueOrPk = false;
                        try (ResultSet pk = metaData.getPrimaryKeys(schema.getName(), null, sourceTable)) {
                            while (pk.next()) {
                                if (sourceField.equalsIgnoreCase(pk.getString("COLUMN_NAME"))) {
                                    isUniqueOrPk = true;
                                    break;
                                }
                            }
                        }
                        if (!isUniqueOrPk) {
                            try (ResultSet idx = metaData.getIndexInfo(schema.getName(), null, sourceTable, true, false)) {
                                while (idx.next()) {
                                    String colName = idx.getString("COLUMN_NAME");
                                    if (sourceField.equalsIgnoreCase(colName)) {
                                        isUniqueOrPk = true;
                                        break;
                                    }
                                }
                            }
                        }

                        rel.setRelationshipType(isUniqueOrPk ? "OneToOne" : "ManyToOne");
                        relationships.add(rel);
                    }

                    // Quan hệ OneToMany (exported keys)
                    ResultSet exportedKeys = metaData.getExportedKeys(schema.getName(), null, table.getTableName());
                    while (exportedKeys.next()) {
                        String sourceTable = exportedKeys.getString("PKTABLE_NAME");
                        String targetTable = exportedKeys.getString("FKTABLE_NAME");
                        String sourceField = exportedKeys.getString("PKCOLUMN_NAME");
                        String targetField = exportedKeys.getString("FKCOLUMN_NAME");

                        String key = sourceTable + ":" + sourceField + "->" + targetTable + ":" + targetField;
                        if (processedRelationships.contains(key)) continue;
                        processedRelationships.add(key);

                        RelationshipDto rel = new RelationshipDto();
                        rel.setSourceTableId(String.valueOf(tableNameToIdMap.get(sourceTable)));
                        rel.setTargetTableId(String.valueOf(tableNameToIdMap.get(targetTable)));
                        rel.setSourceField(sourceField);
                        rel.setTargetField(targetField);
                        rel.setRelationshipType("OneToMany");

                        relationships.add(rel);
                    }

                    table.setRelationships(relationships);
                }

                // 6. Xử lý quan hệ ManyToMany
                for (TableResponseDto table : tableList) {
                    String tableName = table.getTableName();
                    List<String> fkTables = new ArrayList<>();

                    try (ResultSet fk = metaData.getImportedKeys(schema.getName(), null, tableName)) {
                        while (fk.next()) {
                            fkTables.add(fk.getString("PKTABLE_NAME"));
                        }
                    }

                    if (fkTables.size() == 2) {
                        String tableA = fkTables.get(0);
                        String tableB = fkTables.get(1);

                        RelationshipDto rel = new RelationshipDto();
                        rel.setSourceTableId(String.valueOf(tableNameToIdMap.get(tableA)));
                        rel.setTargetTableId(String.valueOf(tableNameToIdMap.get(tableB)));
                        rel.setRelationshipType("ManyToMany");

                        tableList.stream()
                                .filter(t -> t.getTableName().equals(tableA) || t.getTableName().equals(tableB))
                                .forEach(t -> t.getRelationships().add(rel));
                    }
                }

            } catch (SQLException e) {
                logger.error("SQL error while fetching tables: {}", e.getMessage(), e);
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(new MessageResponse(Status.EXCEPTION, "Error fetching tables from database", false, true));
            }

            // 7. Lưu log
            activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET"));

            // 8. Trả kết quả giống hệt getAllTablesFromDatabase
            return ResponseHelper.getResponses(tableList, tableList.size(), 1, HttpStatus.OK);

        } catch (Exception e) {
            logger.error("Unexpected error: {}", e.getMessage(), e);
            activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET"));
            return ResponseEntity.badRequest()
                    .body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }


    @Override
    public ResponseEntity<?> getlistData(String schemaId, String tableName, String ip) {
        String content = "Get list columns of table from getlistData";
        try {
            if (schemaId == null || tableName == null) {
                throw new IllegalArgumentException("schemaId và tableName không được null");
            }

            // 1. Lấy schema từ DB
            Optional<Schema> schemaOpt = schemaRepository.findById(schemaId);
            if (schemaOpt.isEmpty()) {
                return ResponseHelper.getResponseSearchMess(
                        HttpStatus.BAD_REQUEST,
                        new ResponseMess(0, "Schema not found")
                );
            }
            Schema schema = schemaOpt.get();

            // 2. Lấy catalog từ schema
            Catalog catalog = schema.getCatalog();
            if (catalog == null) {
                return ResponseHelper.getResponseSearchMess(
                        HttpStatus.BAD_REQUEST,
                        new ResponseMess(0, "Catalog not found in schema")
                );
            }

            // 3. JDBC URL
            String jdbcUrl = "jdbc:mysql://" + catalog.getHost() + ":" + catalog.getPort() + "/" + schema.getName();
            String username = catalog.getUserName();
            String password = catalog.getPassword();

            String catalogName = schema.getName();
            List<ColumnMetadataDto> columns = new ArrayList<>();

            // 4. Kết nối DB và lấy metadata
            try (Connection connection = DriverManager.getConnection(jdbcUrl, username, password)) {
                DatabaseMetaData metaData = connection.getMetaData();

                // Kiểm tra bảng tồn tại
                String foundTableName = null;
                try (ResultSet tablesRs = metaData.getTables(catalogName, null, "%", new String[]{"TABLE"})) {
                    while (tablesRs.next()) {
                        String currentTable = tablesRs.getString("TABLE_NAME");
                        if (tableName.equalsIgnoreCase(currentTable)) {
                            foundTableName = currentTable;
                            break;
                        }
                    }
                }

                if (foundTableName == null) {
                    throw new RuntimeException("Không tìm thấy bảng: " + tableName);
                }

                // Lấy thông tin các cột
                try (ResultSet colRs = metaData.getColumns(catalogName, null, foundTableName, null)) {
                    int order = 1;
                    while (colRs.next()) {
                        ColumnMetadataDto dto = new ColumnMetadataDto();
                        dto.setFieldName(colRs.getString("COLUMN_NAME"));
                        dto.setDescription(colRs.getString("REMARKS") != null ? colRs.getString("REMARKS") : "");
                        dto.setDatatype(colRs.getString("TYPE_NAME"));
                        dto.setOrder(order++);
                        dto.setHasIndex(0);
                        dto.setIsRequire(colRs.getInt("NULLABLE") == DatabaseMetaData.columnNoNulls ? 1 : 0);
                        dto.setDisplayName(colRs.getString("COLUMN_NAME"));
                        dto.setFormatType("Text");
                        dto.setIsPrimaryKey(0);
                        columns.add(dto);
                    }
                }

                // Đánh dấu khóa chính
                try (ResultSet pkRs = metaData.getPrimaryKeys(catalogName, null, foundTableName)) {
                    while (pkRs.next()) {
                        String pkCol = pkRs.getString("COLUMN_NAME");
                        columns.stream()
                                .filter(col -> col.getFieldName().equalsIgnoreCase(pkCol))
                                .forEach(col -> col.setIsPrimaryKey(1));
                    }
                }

                // Đánh dấu index
                try (ResultSet indexRs = metaData.getIndexInfo(catalogName, null, foundTableName, false, false)) {
                    while (indexRs.next()) {
                        String indexCol = indexRs.getString("COLUMN_NAME");
                        if (indexCol != null) {
                            columns.stream()
                                    .filter(col -> col.getFieldName().equalsIgnoreCase(indexCol))
                                    .forEach(col -> col.setHasIndex(1));
                        }
                    }
                }
            }

            // 5. Lưu log
            activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET"));

            // 6. Trả về format giống getListTable
            return ResponseHelper.getResponses(columns, columns.size(), 1, HttpStatus.OK);

        } catch (Exception e) {
            logger.error("Get list data error: {}", e.getMessage(), e);
            activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET"));
            return ResponseEntity.badRequest()
                    .body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }
}
