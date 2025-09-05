package bkav.com.springboot.services.impl;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.models.Dto.DeleteDto;
import bkav.com.springboot.models.Dto.DeleteDtoV2;
import bkav.com.springboot.models.Dto.QueryInsertDto;
import bkav.com.springboot.models.Dto.ResponseMess;
import bkav.com.springboot.models.Entities.*;
import bkav.com.springboot.models.Enum.FactoryStatus;
import bkav.com.springboot.models.Enum.FactoryType;
import bkav.com.springboot.payload.response.MessageResponse;
import bkav.com.springboot.payload.util.Message;
import bkav.com.springboot.payload.util.Status;
import bkav.com.springboot.repository.ActivityLogRepository;
import bkav.com.springboot.repository.CatalogRepository;
import bkav.com.springboot.repository.QueryRepository;
import bkav.com.springboot.repository.SchemaRepository;
import bkav.com.springboot.services.QueryService;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.sql.*;
import java.util.*;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@Service
public class QueryServiceImpl implements QueryService {

    @Autowired
    private SchemaRepository schemaRepository;

    @Autowired
    private CatalogRepository catalogRepository;

    @Autowired
    private ActivityLogRepository activityLogRepository;

    private SparkSession sparkSession;

    private QueryRepository queryRepository;

    private RedisTemplate redisTemplate;

    private final Logger logger = LoggerFactory.getLogger(CatalogServiceImpl.class);

    private String startWithRD = "Query_search";
    public QueryServiceImpl(SparkSession sparkSession, QueryRepository queryRepository, RedisTemplate redisTemplate) {
        this.sparkSession = sparkSession;
        this.queryRepository = queryRepository;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public ResponseEntity<?> excuteQuery(String query, String schemaId, int pageIdx, int pageSize, String ip) {
        String content = "admin package advanced search";
        int type = 1;

        try {
            logger.info("Executing query: " + query);
            String catalogId = schemaRepository.getCatalogId(schemaId);
            String schemaName = schemaRepository.getSchemaName(schemaId);
            Catalog catalog = catalogRepository.findById(catalogId)
                    .orElseThrow(() -> new RuntimeException("Catalog không tồn tại với ID: " + catalogId));

            String jdbcUrl = "jdbc:mysql://" + catalog.getHost() + ":" + catalog.getPort() + "/" + schemaName;
            String username = catalogRepository.getUsername(catalogId);
            String password = catalogRepository.getPassword(catalogId);

            SparkSession sparkSession = SparkSession.builder()
                    .appName("Execute SQL query")
                    .master("local[*]")
                    .getOrCreate();

            query = query.trim().toLowerCase();

            if (query.startsWith("select")) {
                logger.info("Running SELECT query with Spark...");
                Dataset<Row> result = sparkSession.read()
                        .format("jdbc")
                        .option("url", jdbcUrl)
                        .option("dbtable", "(" + query + ") AS result")
                        .option("user", username)
                        .option("password", password)
                        .option("driver", "com.mysql.cj.jdbc.Driver")
                        .load();

                logger.info("Query thực thi thành công!");

                // Lấy danh sách tên cột
                List<String> columnNames = Arrays.asList(result.columns());

                // Chuyển Dataset<Row> thành List<Map<String, Object>> để data trả ra có dạng key-value cho từng Row
                List<Map<String, Object>> allRows = new ArrayList<>();
                List<Row> rowList = result.collectAsList();
                for (int i = 0; i < rowList.size(); i++) {
                    Map<String, Object> rowData = new HashMap<>();
                    Row row = rowList.get(i);
                    for (int j = 0; j < columnNames.size(); j++) {
                        rowData.put(columnNames.get(j), row.get(j));
                    }
                    allRows.add(rowData);
                }
                logger.info("SELECT query executed successfully. Rows returned: {}", allRows.size());
                Map<String, Object> responseMap = new HashMap<>();
                int start = pageIdx * pageSize;
                int end = Math.min(start + pageSize, allRows.size());
                List<Map<String, Object>> pagedRows = (start >= allRows.size()) ? new ArrayList<>() : allRows.subList(start, end);

                responseMap.put("totalRows", allRows.size());
                responseMap.put("data", pagedRows);
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "Admin", content, new Date(), "POST");
                activityLogRepository.save(activityLogSave);
                return ResponseHelper.getResponses(pagedRows, pagedRows.size(),
                        (int) Math.ceil((double) allRows.size() / pageSize), HttpStatus.OK);
            } else {
                try (Connection connection = DriverManager.getConnection(jdbcUrl, username, password);
                     Statement statement = connection.createStatement()) {
                    logger.info("Running non-SELECT query using JDBC...");
                    boolean isResultSet = statement.execute(query);
                    if (isResultSet) {
                        ResultSet resultSet = statement.getResultSet();
                        List<Map<String, Object>> resultData = new ArrayList<>();
                        ResultSetMetaData metaData = resultSet.getMetaData();
                        int columnCount = metaData.getColumnCount();

                        while (resultSet.next()) {
                            Map<String, Object> rowData = new HashMap<>();
                            for (int i = 1; i <= columnCount; i++) {
                                rowData.put(metaData.getColumnName(i), resultSet.getObject(i));
                            }
                            resultData.add(rowData);
                        }
                        logger.info("Query executed successfully. Rows returned: {}", resultData.size());
                        ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "Admin", content, new Date(), "POST");
                        activityLogRepository.save(activityLogSave);
                        return ResponseHelper.buildResponse(resultData, HttpStatus.OK);
                    } else {
                        int rowsAffected = statement.getUpdateCount();
                        Map<String, Object> responseMap = new HashMap<>();
                        responseMap.put("rowsAffected", rowsAffected);
                        logger.info("Query executed successfully. Rows affected: {}", rowsAffected);
                        ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "Admin", content, new Date(), "POST");
                        activityLogRepository.save(activityLogSave);
                        return ResponseHelper.buildResponse(responseMap, HttpStatus.OK);
                    }
                }
            }
        } catch (Exception e) {
            logger.error("Lỗi khi thực thi query: " + e.getMessage(), e);
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLogSave);
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

    @Override
    public ResponseEntity<?> save(QueryInsertDto queryInsertDto, String ip) {
        logger.info("query detail insert start !");
        String content = "admin data factory insert";
        int type = 1;
        try {
            Schema schema = schemaRepository.getById(queryInsertDto.getSchemaId());
            boolean exsitName = queryRepository.existsBySchemaAndName(schema, queryInsertDto.getName());
            if (exsitName == true) {
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLogSave);
                return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST, new ResponseMess(0, "SchemaId and Name already exist"));
            } else {
                QueryDetail queryDetail = new QueryDetail();
                queryDetail.setName(queryInsertDto.getName());
                queryDetail.setContent(queryInsertDto.getContent());
                queryDetail.setSchema(schema);
                queryDetail.setCreateBy("admin");
                queryDetail.setCreateTime(new Date());
                queryRepository.save(queryDetail);
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLogSave);
                deleteDataFactoryCache();
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "INSERT SUCCESSFULLY"));
            }
        } catch (Exception e) {
            logger.error("error" + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error excepted"));
        }
    }

    @Override
    public ResponseEntity<?> getList(String schemaId, String id, String ip) {
        int type = 1;
        String content = "admin query detail getList";
        try {
            // Kiểm tra cache trong Redis
            String cacheKey = startWithRD + "_id_" + id + "_schemaId_" + schemaId;
            Map<String, Object> cachedData = (Map<String, Object>) redisTemplate.opsForValue().get(cacheKey);
            if (cachedData != null) {
                List<QueryDetail> contentC = (List<QueryDetail>) cachedData.get("content");
                logger.info("Fetching from Redis cache: " + cacheKey);
                return ResponseHelper.buildResponse(contentC, HttpStatus.OK);
            }

            List<QueryDetail> results = new ArrayList<>();
            if (schemaId != null && id == null) {
                Schema schema = schemaRepository.findById(schemaId)
                        .orElseThrow(() -> new RuntimeException("Schema not found"));
                results = queryRepository.findBySchema(schema);
            } else {
                QueryDetail queryDetail = queryRepository.getById(id);
                results.add(queryDetail);
            }

            logger.info("get list data query detail success from db");
            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);

            // Lưu dữ liệu vào Redis
            Map<String, Object> cacheData = new HashMap<>();
            cacheData.put("content", results);
            redisTemplate.opsForValue().set(cacheKey, cacheData, 10, TimeUnit.MINUTES);
            logger.info("Fetching from DB and saving to Redis cache: " + cacheKey);

            return ResponseHelper.buildResponse(results, HttpStatus.OK);

        } catch (Exception e) {
            logger.error("Error: " + e.getMessage());
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

    @Override
    public ResponseEntity<?> delete(DeleteDtoV2 deleteDto, String ip) {
        String content = "admin query detail delete";
        int type = 1;
        try {
            QueryDetail queryDetail = queryRepository.findById(deleteDto.getId())
                    .orElseThrow(() -> new RuntimeException("Query Id not found"));
            queryRepository.delete(queryDetail);
            deleteDataFactoryCache();
            ActivityLog activityLogSave = new ActivityLog(type,ip, 67L, "admin", content, new Date(), "DELETE");
            activityLogRepository.save(activityLogSave);
            logger.info("delete query success: " + deleteDto.getId());
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "DELETE SUCCESSFULLY"));
        } catch (Exception e) {
            logger.error("error" + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0,ip, 67L, "admin", content, new Date(), "DELETE");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.EXPECTATION_FAILED, new ResponseMess(50, "Error excepted"));
        }
    }

    private void deleteDataFactoryCache() {
        Set<String> keys = redisTemplate.keys(startWithRD + "*");
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
            logger.info("Deleted keys: " + keys);
        } else {
            logger.info("No matching keys found.");
        }
    }
}
