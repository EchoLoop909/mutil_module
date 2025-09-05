package bkav.com.springboot.services.impl;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.models.Dto.CatalogDto;
import bkav.com.springboot.models.Dto.CatalogInsertDto;
import bkav.com.springboot.models.Dto.ResponseMess;
import bkav.com.springboot.models.Entities.ActivityLog;
import bkav.com.springboot.models.Entities.Catalog;
import bkav.com.springboot.models.Entities.DataField;
import bkav.com.springboot.models.Entities.Schema;
import bkav.com.springboot.models.Enum.TypeCatalog;
import bkav.com.springboot.payload.response.MessageResponse;
import bkav.com.springboot.payload.util.Message;
import bkav.com.springboot.payload.util.Status;
import bkav.com.springboot.repository.ActivityLogRepository;
import bkav.com.springboot.repository.CatalogRepository;
import bkav.com.springboot.repository.DataFieldRepository;
import bkav.com.springboot.repository.DataTableRepository;
import bkav.com.springboot.services.CatalogService;
import lombok.RequiredArgsConstructor;
import org.apache.spark.sql.*;
import org.apache.spark.sql.types.DataTypes;
import org.apache.spark.sql.types.StructField;
import org.apache.spark.sql.types.StructType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.sql.*;
import java.util.*;
import java.util.Date;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CatalogServiceImpl implements CatalogService {

    @Autowired
    ActivityLogRepository activityLogRepository;

    @Autowired
    CatalogRepository catalogRepository;

    private final SparkSession sparkSession;

    private final Logger logger = LoggerFactory.getLogger(CatalogServiceImpl.class);

    @Autowired
    private DataTableRepository dataTableRepository;

    @Autowired
    private DataFieldRepository dataFieldRepository;

    @Override
    public ResponseEntity<?> getCatalogs(String name, String typeCatalog, int pageIdx, int pageSize, String ip) {
        String content = "Admin get catalogs";
        int type = 1;
        try {
            logger.info("Starting getCatalogs with parameters: name={}, typeCatalog={}, page={}, size={}",
                    name, typeCatalog, pageIdx, pageSize);

            List<Catalog> allCatalogs = catalogRepository.findAll();

            // Filtering catalogs based on parameters
            List<Catalog> filteredCatalogs = allCatalogs.stream().filter(catalog -> {
                if (name != null && !catalog.getName().toLowerCase().contains(name.toLowerCase()))
                    return false;
                if (typeCatalog != null && !catalog.getTypeCatalog().name().equalsIgnoreCase(typeCatalog))
                    return false;
                return true;
            }).collect(Collectors.toList());

            logger.info("Filtered catalogs count: {}", filteredCatalogs.size());

            // Grouping and counting catalogs based on type
            Map<String, Long> typeCatalogCount = filteredCatalogs.stream()
                    .collect(Collectors.groupingBy(catalog -> catalog.getTypeCatalog().name(), Collectors.counting()));

            // Sorting
            filteredCatalogs.sort(Comparator.comparing(Catalog::getName, String.CASE_INSENSITIVE_ORDER));

            // Pagination
            int start = Math.min(pageIdx * pageSize, filteredCatalogs.size());
            int end = Math.min(start + pageSize, filteredCatalogs.size());
            List<Catalog> pagedCatalogs = filteredCatalogs.subList(start, end);

            // Convert to DTO
            List<CatalogDto> dtoList = pagedCatalogs.stream()
                    .map(catalog -> new CatalogDto(
                            catalog.getId(),
                            catalog.getName(),
                            catalog.getUserName(),
                            catalog.getPassword(),
                            catalog.getHost(),
                            catalog.getPort(),
                            catalog.getDescription(),
                            catalog.getTypeCatalog().toString()
                    ))
                    .collect(Collectors.toList());

            // Prepare response map
            Map<String, Object> responseMap = new HashMap<>();
            responseMap.put("catalogs", dtoList);

            logger.info("GetCatalogs completed successfully.");
            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);

            return ResponseHelper.getResponses(responseMap, dtoList.size(),
                    (int) Math.ceil((double) filteredCatalogs.size() / pageSize), HttpStatus.OK);

        } catch (Exception e) {
            logger.error("Error: ", e);
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }


    @Override
    public ResponseEntity<?> createCatalog(CatalogInsertDto catalogInsertDto, String ip) {
        String content = "admin package advanced search";
        int type = 1;

        try {
            boolean isConnected = testConnection(
                    catalogInsertDto.getHost(),
                    catalogInsertDto.getPort(),
                    catalogInsertDto.getUsername(),
                    catalogInsertDto.getPassword()
            );

            if (!isConnected) {
                return ResponseEntity.status(500).body("Lỗi: Không thể kết nối đến MySQL Server.");
            }

            Optional<Catalog> existingCatalog = catalogRepository.findByHostAndPort(
                    catalogInsertDto.getHost(),
                    catalogInsertDto.getPort());

            if (existingCatalog.isPresent()) {
                return ResponseEntity.status(400).body("Catalog đã tồn tại, không cần thêm mới.");
            }

            String username = catalogInsertDto.getUsername();
            String password = catalogInsertDto.getPassword();

            Catalog catalog = new Catalog();
            catalog.setHost(catalogInsertDto.getHost());
            catalog.setPort(String.valueOf(catalogInsertDto.getPort()));
            catalog.setName(catalogInsertDto.getName());
            catalog.setDescription(catalogInsertDto.getDescription());
            catalog.setUserName(username);
            catalog.setCreateBy("admin");
            catalog.setCreateTime(new Date());
            catalog.setUpdateBy("admin");
            catalog.setModifyTime(new Date());
            catalog.setPassword(password);
            catalog.setTypeCatalog(catalogInsertDto.getTypeCatalog());

            catalogRepository.save(catalog);

            logger.info("✅ Kết nối và lưu catalog thành công!");
            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "Admin", content, new Date(), "DELETE");
            activityLogRepository.save(activityLogSave);

            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "CONNECT TO NEW CATALOG SUCCESSFULLY"));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Lỗi kết nối: " + e.getMessage());
        }
    }


    private boolean testConnection(String host, String port, String username, String password) {
        try {
            SparkSession spark = SparkSession.builder()
                    .appName("MySQL Connection Test")
                    .master("local[*]")
                    .getOrCreate();

            String jdbcUrl = "jdbc:mysql://" + host + ":" + port + "/mysql";

            Dataset<Row> df = spark.read()
                    .format("jdbc")
                    .option("url", jdbcUrl)
                    .option("query", "SELECT 1")
                    .option("user", username)
                    .option("password", password)
                    .load();

            logger.info("Kết nối thành công đến MySQL: " + host + ":" + port);
            return true;
        } catch (Exception e) {
            logger.error("Lỗi kết nối MySQL: " + e.getMessage());
            return false;
        }
    }

}
