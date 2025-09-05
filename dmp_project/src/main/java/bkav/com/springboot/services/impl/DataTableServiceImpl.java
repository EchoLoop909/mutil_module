package bkav.com.springboot.services.impl;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.models.Dto.DataFieldDto;
import bkav.com.springboot.models.Entities.*;
import bkav.com.springboot.models.Enum.TypeCatalog;
import bkav.com.springboot.payload.response.MessageResponse;
import bkav.com.springboot.payload.util.Message;
import bkav.com.springboot.payload.util.Status;
import bkav.com.springboot.repository.ActivityLogRepository;
import bkav.com.springboot.repository.DataFieldRepository;
import bkav.com.springboot.repository.DataTableRepository;
import bkav.com.springboot.services.DataTableService;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class DataTableServiceImpl implements DataTableService {

    private static final Logger logger = LoggerFactory.getLogger(SchemaServiceImpl.class);

    @Autowired
    ActivityLogRepository activityLogRepository;

    @Autowired
    DataFieldRepository dataFieldRepository;

    @Autowired
    ModelMapper modelMapper;

    @Autowired
    private DataTableRepository dataTableRepository;

    @Autowired
    private SparkSession sparkSession;

    @Override
    public ResponseEntity<?> getFields(String tableId, String ip, int pageIdx, int pageSize) {
        String content = "Admin get fields";
        int type = 1;
        try {
            logger.info("Starting getFields with tableId={}, page={}, size={}", tableId, pageIdx, pageSize);

            if (!dataTableRepository.existsById(tableId)) {
                logger.warn("TableId {} not found", tableId);
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new MessageResponse(Status.NOT_EXITS, "TableId not found", false, true));
            }

            List<DataField> allFields = dataFieldRepository.findByTableId(tableId);
            logger.info("Total fields found: {}", allFields.size());

            allFields.sort(Comparator.comparing(DataField::getName, String.CASE_INSENSITIVE_ORDER));

            int start = (pageIdx - 1) * pageSize;

            if (start >= allFields.size()) {
                start = allFields.size();
            }

            int end = Math.min(start + pageSize, allFields.size());
            List<DataField> pagedFields = allFields.subList(start, end);


            List<DataFieldDto> dtoList = pagedFields.stream()
                    .map(field -> modelMapper.map(field, DataFieldDto.class))
                    .collect(Collectors.toList());

            dtoList.forEach(dto -> dto.setTableId(tableId));

            Map<String, Object> responseMap = new HashMap<>();
            responseMap.put("fields", dtoList);

            logger.info("GetFields completed successfully.");
            activityLogRepository.save(new ActivityLog(type, ip, 67L, "admin", content, new Date(), "GET"));

            return ResponseHelper.getResponses(responseMap, dtoList.size(),
                    (int) Math.ceil((double) allFields.size() / pageSize), HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error: " + e.getMessage());
            activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET"));
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

    @Override
    public ResponseEntity<?> getData(String tableId, String ip, int pageIdx, int pageSize) {
        int type = 1;
        String content = "admin data table getData";
        try {
            Optional<DataTable> dataTableOpt = dataTableRepository.findById(tableId);
            if (!dataTableOpt.isPresent()) {
                return ResponseEntity.badRequest().body(new MessageResponse(Status.FAIL, "Id not found", false, true));
            }
            DataTable table = dataTableOpt.get();
            Catalog catalog = table.getSchema().getCatalog();
            if (catalog.getTypeCatalog() == TypeCatalog.MySQL) {
                SparkSession spark = SparkSession.builder()
                        .appName("Spark MySQL Pagination")
                        .master("local[*]") // Chạy trên local
                        .getOrCreate();

                Dataset<Row> resultSet = getPaginatedData(spark, table, pageIdx, pageSize);
                long totalElements = getTotalRowCount(spark, table);
                int totalPages = (int) Math.ceil((double) totalElements / pageSize);

                // Convert Dataset<Row> to List<Map<String, Object>> để trả về JSON
                List<Map<String, Object>> results = resultSet.collectAsList().stream()
                        .map(row -> {
                            Map<String, Object> map = new HashMap<>();
                            for (String field : resultSet.columns()) {
                                map.put(field, row.getAs(field));
                            }
                            return map;
                        })
                        .collect(Collectors.toList()); //

                spark.close(); // Đóng SparkSession để tránh rò rỉ tài nguyên

                logger.info("get list data table success, page: " + pageIdx + ", size: " + pageSize);

                // Lưu log hoạt động
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "GET");
                activityLogRepository.save(activityLogSave);

                return ResponseHelper.getResponses(results, totalElements, totalPages, HttpStatus.OK);
            }

            return ResponseEntity.badRequest().body(new MessageResponse(Status.FAIL, "Invalid catalog type", false, true));
        } catch (Exception e) {
            logger.error("Error: " + e.getMessage());
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

    public static Dataset<Row> getPaginatedData(SparkSession spark, DataTable table, int page, int pageSize) {
        int offset = (page - 1) * pageSize;
        String tableName = table.getName();
        String schemaName = table.getSchema().getName();
        Catalog catalog = table.getSchema().getCatalog();
        String jdbcUrl = "jdbc:mysql://" + catalog.getHost() + ":" + catalog.getPort() + "/" + schemaName;
        String query = String.format("SELECT * FROM %s.%s LIMIT %d OFFSET %d", schemaName, tableName, pageSize, offset);

        Properties connectionProperties = new Properties();
        connectionProperties.put("user", catalog.getUserName());
        connectionProperties.put("password", catalog.getPassword());
        connectionProperties.put("driver", "com.mysql.cj.jdbc.Driver");

        return spark.read()
                .format("jdbc")
                .option("url", jdbcUrl)
                .option("dbtable", "(" + query + ") as tmp_table")
                .option("user", catalog.getUserName())
                .option("password", catalog.getPassword())
                .option("driver", "com.mysql.cj.jdbc.Driver")
                .load();
    }

    public static long getTotalRowCount(SparkSession spark, DataTable table) {
        String tableName = table.getName();
        String schemaName = table.getSchema().getName();
        Catalog catalog = table.getSchema().getCatalog();
        String jdbcUrl = "jdbc:mysql://" + catalog.getHost() + ":" + catalog.getPort() + "/" + schemaName;
        String query = String.format("SELECT COUNT(*) AS total FROM %s.%s", schemaName, tableName);

        Properties connectionProperties = new Properties();
        connectionProperties.put("user", catalog.getUserName());
        connectionProperties.put("password", catalog.getPassword());
        connectionProperties.put("driver", "com.mysql.cj.jdbc.Driver");

        Dataset<Row> countDataset = spark.read()
                .format("jdbc")
                .option("url", jdbcUrl)
                .option("dbtable", "(" + query + ") as count_table")
                .option("user", catalog.getUserName())
                .option("password", catalog.getPassword())
                .option("driver", "com.mysql.cj.jdbc.Driver")
                .load();

        return countDataset.collectAsList().get(0).getLong(0);
    }
}
