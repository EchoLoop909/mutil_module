package bkav.com.springboot.services.impl.DataSource;

import bkav.com.springboot.ResHelper.ResponseHelper;

import bkav.com.springboot.config.EnableTenantFilter;
import bkav.com.springboot.helper.ConnectDB;
import bkav.com.springboot.models.Dto.DataSourceDto.DataSourceInsertDto;
import bkav.com.springboot.models.Dto.DataSourceDto.DataTableSyncDto;
import bkav.com.springboot.models.Dto.ResponseMess;
import bkav.com.springboot.models.Entities.ActivityLog;

import bkav.com.springboot.models.Entities.DataSource.DMPDataField;
import bkav.com.springboot.models.Entities.DataSource.DMPDataTable;
import bkav.com.springboot.models.Entities.DataSource.DataSourceInte;
import bkav.com.springboot.models.Enum.DataSourceEngine;
import bkav.com.springboot.repository.ActivityLogRepository;
import bkav.com.springboot.repository.DataSource.DMPDataFieldRepository;
import bkav.com.springboot.repository.DataSource.DataSourceInteRepository;
import bkav.com.springboot.repository.DataSource.DMPDataTableRepository;

import bkav.com.springboot.services.DataSource.DMPDataTableService;
import bkav.com.springboot.services.DataSource.DMPDataTableService;

import bkav.com.springboot.tenant.TenantContextHolder;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.sql.*;
import java.util.Date;
import java.util.*;

import static bkav.com.springboot.services.impl.DataSource.DataSourceInteServiceImpl.getElasticsearchSchema;
import static bkav.com.springboot.services.impl.DataSource.DataSourceInteServiceImpl.getIndices;


@Service
public class DMPDataTableServiceImpl implements DMPDataTableService {
    private static final Logger logger = LoggerFactory.getLogger(DMPDataTableServiceImpl.class);

    @Autowired
    private ActivityLogRepository activityLogRepository;

    @Autowired
    private DMPDataTableRepository dataTableRepository;

    @Autowired
    private DataSourceInteRepository dataSourceInteRepository;

    @Autowired
    private DMPDataFieldRepository dataFieldRepository;

    @Autowired
    ModelMapper modelMapper;

    @Autowired
    private ElasticsearchServiceImpl elasticsearchService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static long sizeES = 0;

    private static Integer pageES = 0;

    @Override
    @EnableTenantFilter
    public Object getList(Long id, int pageIdx, int pageSize, String ip) {
        String content = "admin data table get list";
        int type = 1;
        try {
            List<DMPDataTable> dataTables = new ArrayList<>();
            Pageable paging = PageRequest.of(pageIdx, pageSize);
            Page<DMPDataTable> pageTest;
            if (id == null) {
                pageTest = dataTableRepository.findAll(paging);
            } else {
                pageTest = dataTableRepository.findDataTables(id, TenantContextHolder.getTenantId(), paging);
            }
            dataTables = pageTest.getContent();

            logger.info("get list data table success page: " + pageIdx + " size: " + pageIdx);
            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            logger.info("insert success activity log");
            return ResponseHelper.getResponses(dataTables, pageTest.getTotalElements(), pageTest.getTotalPages(), HttpStatus.OK);
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error exception"));
        }
    }

//    @Override
//    public Object getDataByDataTableId(Long id, int pageIdx, int pageSize, String ip) {
//        String content = "admin data table get data";
//        int type = 1;
//        try {
//            logger.info("getDataByDataTableId start !");
//            Optional<DataTable> dataTableOptional = dataTableRepository.findById(id);
//            List<Map<String, Object>> data = new ArrayList<>();
//            if (dataTableOptional.isPresent()) {
//                DataTable dataTable = dataTableOptional.get();
//                DataSourceInte dataSourceInte = dataTable.getData_source();
//                if (dataSourceInte != null && !dataSourceInte.getEngine().equals(DataSourceEngine.Elasticsearch)) {
//                    logger.info("!= ES");
//                    try (Connection conn = DriverManager.getConnection(dataSourceInte.getUrl(), dataSourceInte.getUsername(), dataSourceInte.getPassword())) {
//                        String query = String.format("SELECT * FROM %s", dataTable.getTableName());
//                        Statement stmt = conn.createStatement();
//                        ResultSet rs = stmt.executeQuery(query);
//                        ResultSetMetaData rsmd = rs.getMetaData();
//                        int columnCount = rsmd.getColumnCount();
//                        while (rs.next()) {
//                            Map<String, Object> row = new HashMap<>();
//                            for (int i = 1; i <= columnCount; i++) {
//                                String colName = rsmd.getColumnName(i);
//                                Object colValue = rs.getObject(i);
//                                row.put(colName, colValue);
//                            }
//                            data.add(row);
//                        }
//                        // Apply pagination
//                        int start = pageIdx * pageSize;
//                        int end = Math.min(start + pageSize, data.size());
//                        List<Map<String, Object>> pagedData = data.subList(start, end);
//
//                        logger.info("get data successful");
//                        ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
//                        activityLogRepository.save(activityLogSave);
//                        return ResponseHelper.getResponses(pagedData, data.size(), data.size() / pageSize, HttpStatus.OK);
//                    }
//                    catch (Exception e) {
//                        logger.error("error: " + e.getMessage());
//                        ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
//                        activityLogRepository.save(activityLogSave);
//                        return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error exception"));
//                    }
//                } else if (dataSourceInte != null && dataSourceInte.getEngine().equals(DataSourceEngine.Elasticsearch)) {
//                    logger.info("ES");
//                    List<Map<String, Object>> result = getIndexDataWithPagination(dataSourceInte.getUrl(), dataTable.getTableName(), pageIdx, pageSize);
//                    logger.info("🔹 Dữ liệu từ Elasticsearch (Page " + pageIdx + ", Size " + pageSize + "):");
//                    ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
//                    activityLogRepository.save(activityLogSave);
//                    return ResponseHelper.getResponses(result, sizeES, pageES, HttpStatus.OK);
//
//                } else {
//                    logger.error("DataSourceInte is null for DataTable with id " + id);
//                    ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
//                    activityLogRepository.save(activityLogSave);
//                    return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR, new ResponseMess(500, "DataSourceInte not found"));
//                }
//            } else {
//                logger.error("DataTable with id " + id + " not found");
//                ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
//                activityLogRepository.save(activityLogSave);
//                return ResponseHelper.getResponseSearchMess(HttpStatus.NOT_FOUND, new ResponseMess(404, "DataTable not found"));
//            }
//        } catch (Exception e) {
//            logger.error("error: " + e.getMessage());
//            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
//            activityLogRepository.save(activityLogSave);
//            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error exception"));
//        }
//    }

    @Override
    @EnableTenantFilter
    public Object getDataByDataTableId(Long id, int pageIdx, int pageSize, String ip) {
        String content = "admin data table get data";
        int type = 1;

        try {
            logger.info("getDataByDataTableId start !");
            Optional<DMPDataTable> dataTableOptional = dataTableRepository.findById(id);
            List<Map<String, Object>> data = new ArrayList<>();

            if (dataTableOptional.isPresent()) {
                DMPDataTable dataTable = dataTableOptional.get();
                DataSourceInte dataSourceInte = dataTable.getData_source();

                if (dataSourceInte != null && dataSourceInte.getEngine() != DataSourceEngine.Elasticsearch) {
                    logger.info("Engine is not Elasticsearch");

                    try (Connection conn = ConnectDB.getConnection(
                            dataSourceInte.getUrl(),
                            dataSourceInte.getUsername(),
                            dataSourceInte.getPassword())) {

                        String query;
                        if (dataSourceInte.getEngine() == DataSourceEngine.Microsoft_SQL_Server) {
                            query = "SELECT * FROM [" + dataTable.getTableName() + "]";
                        } else {
                            query = "SELECT * FROM `" + dataTable.getTableName() + "`";
                        }

                        logger.debug("Executing query: " + query);
                        Statement stmt = conn.createStatement();
                        ResultSet rs = stmt.executeQuery(query);
                        ResultSetMetaData rsmd = rs.getMetaData();
                        int columnCount = rsmd.getColumnCount();

                        while (rs.next()) {
                            Map<String, Object> row = new HashMap<>();
                            for (int i = 1; i <= columnCount; i++) {
                                row.put(rsmd.getColumnName(i), rs.getObject(i));
                            }
                            data.add(row);
                        }

                        // Apply pagination
                        int start = pageIdx * pageSize;
                        int end = Math.min(start + pageSize, data.size());
                        List<Map<String, Object>> pagedData = data.subList(start, end);

                        logger.info("Get data successful: total {} records", data.size());
                        activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET"));

                        return ResponseHelper.getResponses(pagedData, data.size(), (int) Math.ceil((double) data.size() / pageSize), HttpStatus.OK);

                    } catch (Exception e) {
                        logger.error("Error when fetching data: {}", e.getMessage(), e);
                        activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET"));
                        return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error exception"));
                    }

                } else if (dataSourceInte != null && dataSourceInte.getEngine() == DataSourceEngine.Elasticsearch) {
                    logger.info("Engine is Elasticsearch");

                    List<Map<String, Object>> result = getIndexDataWithPagination(dataSourceInte.getUrl(), dataTable.getTableName(), pageIdx, pageSize);
                    logger.info("Elasticsearch returned {} results", result.size());

                    activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET"));
                    return ResponseHelper.getResponses(result, sizeES, pageES, HttpStatus.OK);
                } else {
                    logger.error("DataSourceInte is null for DataTable ID: {}", id);
                    activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET"));
                    return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR, new ResponseMess(500, "DataSourceInte not found"));
                }

            } else {
                logger.error("DataTable with ID {} not found", id);
                activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET"));
                return ResponseHelper.getResponseSearchMess(HttpStatus.NOT_FOUND, new ResponseMess(404, "DataTable not found"));
            }

        } catch (Exception e) {
            logger.error("Unexpected error: {}", e.getMessage(), e);
            activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET"));
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error exception"));
        }
    }

    @Override
    @EnableTenantFilter
    public Object search(Long id, String keyword, int pageIdx, int pageSize, String ip) {
        String content = "admin data table search data";
        int type = 1;
        try {
            logger.info("search data start !");
            Optional<DMPDataTable> dataTableOptional = dataTableRepository.findById(id);
            if (dataTableOptional.isPresent()) {
                String tableName = dataTableOptional.get().getTableName();
                DataSourceEngine engine = dataTableOptional.get().getData_source().getEngine();
                List<String> columnNames = dataFieldRepository.getColumnNames(id, TenantContextHolder.getTenantId());
                List<Map<String, Object>> responseList = new ArrayList<>();
                List<Map<String, Object>> pagedData = null;
                int totalElements = 0;
                int totalPages = 0;

                if (engine.equals(DataSourceEngine.Elasticsearch)) {
                    logger.info("search data Elasticsearch");
                    String esUrl = dataTableOptional.get().getData_source().getUrl();
                    List<String> columnNamesES = dataFieldRepository.getColumnNamesES(id, TenantContextHolder.getTenantId());
                    // Gọi Elasticsearch search function
                    HashMap<String, Object> esResult = elasticsearchService.searchByKeyword(esUrl, tableName, columnNamesES, keyword, pageIdx, pageSize);
                    // Lấy dữ liệu từ Elasticsearch response
                    responseList = (List<Map<String, Object>>) esResult.get("object");
                    totalElements = (int) esResult.get("totalElements");
                    totalPages = (int) esResult.get("totalPages");
                    pagedData = responseList;
                } else {
                    logger.info("search data != Elasticsearch");
                    List<Object[]> results = dataTableRepository.searchDataTable(tableName, keyword);
                    for (Object[] row : results) {
                        Map<String, Object> rowData = new HashMap<>();
                        for (int i = 0; i < row.length; i++) {
                            rowData.put(columnNames.get(i), row[i]);
                        }
                        responseList.add(rowData);
                    }

                    totalElements = responseList.size();
                    totalPages = (int) Math.ceil((double) totalElements / pageSize);
                    int fromIndex = pageIdx * pageSize;
                    int toIndex = Math.min(fromIndex + pageSize, totalElements);
                    if (fromIndex >= totalElements || fromIndex > toIndex) {
                        pagedData = Collections.emptyList();
                    } else {
                        pagedData = responseList.subList(fromIndex, toIndex);
                    }
                }

                logger.info("search data successful");
                ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
                activityLogRepository.save(activityLogSave);

                return ResponseHelper.getResponses(pagedData, totalElements, totalPages, HttpStatus.OK);

            } else {
                logger.error("DataSourceInte is null for DataTable with id " + id);
                ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
                activityLogRepository.save(activityLogSave);
                return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR, new ResponseMess(500, "DataSourceInte not found"));
            }
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error exception"));
        }



    }

    public Boolean insert(DMPDataTable dataTable, String ip) {
        if (dataTable.getData_source() == null) {
            return false;
        }
        try {
            DataSourceInte dataSourceInte = dataSourceInteRepository.getById(dataTable.getData_source().getId());
            if (dataSourceInte == null) {
                return false;
            }
            dataTable.setData_source(dataSourceInte);
            DMPDataTable ObjectResult = modelMapper.map(dataTable, DMPDataTable.class);
            System.out.println(ObjectResult);
            dataTableRepository.save(ObjectResult);

            return true;
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            return false;
        }
    }

//    @Override
//    public Object syncDatasource(DataTableSyncDto dataTableSyncDto, String ip) {
//        Long dataSourceId = dataTableSyncDto.getDatasourceId();
//        List<String> listTableDelete = new ArrayList<>();
//        List<String> listTableNew = new ArrayList<>();
//        List<String> tb_of_dbB = new ArrayList<>();
//        List<String> tb_of_dbA = new ArrayList<>();
//        /* A  --  một database,table,field bất kỳ        B  --  database, table, field của lgsp  */
//
//        // tạo một kết nối đến database
//        DataSourceInte dataSourceInte = dataSourceInteRepository.getById(dataSourceId);
//        if(dataSourceInte.getEngine().equals(DataSourceEngine.Elasticsearch)){
//            updateES(dataSourceInte.getId());
//        }else{
//            Connection conn = ConnectDB.getConnection(dataSourceInte.getUrl(), dataSourceInte.getUsername(), dataSourceInte.getPassword());
//
//            // ----------- lấy danh sách tên  bảng thuộc datatable của lgsp
//            tb_of_dbB = dataTableRepository.listTableName(dataSourceId);
//
//            //-------------- lấy danh sách tên bảng thuộc 1 database bất kỳ
//            try (PreparedStatement pstmt = conn.prepareStatement("SHOW TABLES")) {
//                ResultSet rs = pstmt.executeQuery();
//                while (rs.next()) {
//                    tb_of_dbA.add(rs.getString(1));
//                }
//                System.out.println("tb_of_dbA-------- " + tb_of_dbA);
//                System.out.println("tb_of_dbB-------- " + tb_of_dbB);
//            } catch (SQLException e) {
//                e.printStackTrace();
//                return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error exception"));
//            }
//
//        /* tìm danh sách table có trong table A nhưng không có trong table B
//           * danh sách này sau khi đồng bộ sẽ được add vòa table datafield của database lgsp
//            ==> thu được list table cần insert vào db B
//         */
//            int count_table_new = 0;
//            for (int i = 0; i < tb_of_dbA.size(); i++) {
//                for (int j = 0; j < tb_of_dbB.size(); j++) {
//                    if (tb_of_dbA.get(i).equals(tb_of_dbB.get(j))) {
//                        count_table_new++;
//                    }
//                }
//                if (count_table_new == 0) {
//                    listTableNew.add(tb_of_dbA.get(i));
//                }
//                count_table_new = 0;
//            }
//            /* tìm danh sách table có trong table B nhưng không có trong table A
//             *      sau khi đồng bộ những bản ghi này sẽ bị xóa khỏi table datatable của search_engine
//             *  */
//            System.out.println("listTableNew------ " + listTableNew);
//            int count_table_delete = 0;
//            for (int i = 0; i < tb_of_dbB.size(); i++) {
//                for (int j = 0; j < tb_of_dbA.size(); j++) {
//                    if (tb_of_dbB.get(i).equals(tb_of_dbA.get(j))) {
//                        count_table_delete++;
//                    }
//                }
//                if (count_table_delete == 0) {
//                    listTableDelete.add(tb_of_dbB.get(i));
//                }
//                count_table_delete = 0;
//            }
//
//            System.out.println("listTableDelete------" + listTableDelete);
//            // ---------------  Xóa các bảng trong listTableDelete ---------------
//            for (String tableName : listTableDelete) {
//                DataTable dataTable = dataTableRepository.getDataTableByName(tableName, dataSourceId);
//                if (dataTable != null) {
//                    try {
//                        dataTableRepository.deleteById(dataTable.getDataTableID());
//                    } catch (Exception e) {
//                        e.printStackTrace();
//                        return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error exception"));
//                    }
//                }
//            }
//
//            // -------------- Thêm các bảng trong listTableNew vào bảng data table --------------
//            for (String tableName : listTableNew) {
//                System.out.println("tableNameNew ------- " + tableName);
//                DataTable dataTable = dataTableRepository.getDataTableByName(tableName, dataSourceId);
//                if (dataTable == null) {
//                    try {
//                        DataTable dataTableNew = new DataTable();
//                        dataTableNew.setTableName(tableName);
//                        dataTableNew.setActivated(true);
//                        dataTableNew.setIsDelete(0L);
//                        dataTableNew.setCreatedDate(new Date());
//                        dataTableNew.setModifiedDate(new Date());
//                        dataTableNew.setCreateBy("admin");
//                        dataTableNew.setUpdateBy("admin");
//                        dataTableNew.setData_source(dataSourceInte);
//                        dataTableRepository.save(dataTableNew);
//
//                        // Query to get table structure
//                        String describeQuery = String.format("DESCRIBE %s", tableName);
//                        Statement describeStmt = conn.createStatement();
//                        ResultSet describeRs = describeStmt.executeQuery(describeQuery);
//
//                        // Process and save table structure
//                        while (describeRs.next()) {
//                            String fieldName = describeRs.getString("Field");
//                            String fieldType = describeRs.getString("Type");
//
//                            // Save table structure information to your database
//                            DataField dataField = new DataField();
//                            dataField.setData_table(dataTableNew);
//                            dataField.setFieldName(fieldName);
//                            dataField.setFieldType(fieldType);
//                            dataField.setIsActivated(true);
//                            dataField.setCreatedDate(new Date());
//                            dataField.setModifiedDate(new Date());
//                            dataField.setCreateBy("admin");
//                            dataField.setUpdateBy("admin");
//                            // Save TableStructure entity to database
//                            dataFieldRepository.save(dataField);
//                        }
//                    } catch (Exception e) {
//                        e.printStackTrace();
//                        return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error exception"));
//                    }
//                }
//            }
//
//            System.out.println("data table sau khi xoa-them ------ " + dataTableRepository.listTableName(dataSourceId));
//        }
//        return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "SUCCESS"));
//    }

    @Override
    public Object syncDatasource(DataTableSyncDto dataTableSyncDto, String ip) {
        Long dataSourceId = dataTableSyncDto.getDatasourceId();
        List<String> listTableDelete = new ArrayList<>();
        List<String> listTableNew = new ArrayList<>();
        List<String> tb_of_dbB = new ArrayList<>();
        List<String> tb_of_dbA = new ArrayList<>();

        DataSourceInte dataSourceInte = dataSourceInteRepository.getById(dataSourceId);
        DataSourceEngine engine = dataSourceInte.getEngine();

        if (engine == DataSourceEngine.Elasticsearch) {
            updateES(dataSourceInte.getId());
        } else if (engine == DataSourceEngine.MySQL) {
            Connection conn = ConnectDB.getConnection(dataSourceInte.getUrl(), dataSourceInte.getUsername(), dataSourceInte.getPassword());
            // ----------- lấy danh sách tên  bảng thuộc datatable của lgsp
            tb_of_dbB = dataTableRepository.listTableName(dataSourceId);

            //-------------- lấy danh sách tên bảng thuộc 1 database bất kỳ
            try (PreparedStatement pstmt = conn.prepareStatement("SHOW TABLES")) {
                ResultSet rs = pstmt.executeQuery();
                while (rs.next()) {
                    tb_of_dbA.add(rs.getString(1));
                }
                System.out.println("tb_of_dbA-------- " + tb_of_dbA);
                System.out.println("tb_of_dbB-------- " + tb_of_dbB);
            } catch (SQLException e) {
                e.printStackTrace();
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error exception"));
            }

        /* tìm danh sách table có trong table A nhưng không có trong table B
           * danh sách này sau khi đồng bộ sẽ được add vòa table datafield của database lgsp
            ==> thu được list table cần insert vào db B
         */
            int count_table_new = 0;
            for (int i = 0; i < tb_of_dbA.size(); i++) {
                for (int j = 0; j < tb_of_dbB.size(); j++) {
                    if (tb_of_dbA.get(i).equals(tb_of_dbB.get(j))) {
                        count_table_new++;
                    }
                }
                if (count_table_new == 0) {
                    listTableNew.add(tb_of_dbA.get(i));
                }
                count_table_new = 0;
            }
            /* tìm danh sách table có trong table B nhưng không có trong table A
             *      sau khi đồng bộ những bản ghi này sẽ bị xóa khỏi table datatable của search_engine
             *  */
            System.out.println("listTableNew------ " + listTableNew);
            int count_table_delete = 0;
            for (int i = 0; i < tb_of_dbB.size(); i++) {
                for (int j = 0; j < tb_of_dbA.size(); j++) {
                    if (tb_of_dbB.get(i).equals(tb_of_dbA.get(j))) {
                        count_table_delete++;
                    }
                }
                if (count_table_delete == 0) {
                    listTableDelete.add(tb_of_dbB.get(i));
                }
                count_table_delete = 0;
            }

            System.out.println("listTableDelete------" + listTableDelete);
            // ---------------  Xóa các bảng trong listTableDelete ---------------
            for (String tableName : listTableDelete) {
                DMPDataTable dataTable = dataTableRepository.getDataTableByName(tableName, dataSourceId);
                if (dataTable != null) {
                    try {
                        dataTableRepository.deleteById(dataTable.getDataTableID());
                    } catch (Exception e) {
                        e.printStackTrace();
                        return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error exception"));
                    }
                }
            }

            // -------------- Thêm các bảng trong listTableNew vào bảng data table --------------
            for (String tableName : listTableNew) {
                System.out.println("tableNameNew ------- " + tableName);
                DMPDataTable dataTable = dataTableRepository.getDataTableByName(tableName, dataSourceId);
                if (dataTable == null) {
                    try {
                        DMPDataTable dataTableNew = new DMPDataTable();
                        dataTableNew.setTableName(tableName);
                        dataTableNew.setActivated(true);
                        dataTableNew.setIsDelete(0L);
                        dataTableNew.setCreatedDate(new Date());
                        dataTableNew.setModifiedDate(new Date());
                        dataTableNew.setCreateBy("admin");
                        dataTableNew.setUpdateBy("admin");
                        dataTableNew.setData_source(dataSourceInte);
                        dataTableRepository.save(dataTableNew);

                        // Query to get table structure
                        String describeQuery = String.format("DESCRIBE %s", tableName);
                        Statement describeStmt = conn.createStatement();
                        ResultSet describeRs = describeStmt.executeQuery(describeQuery);

                        // Process and save table structure
                        while (describeRs.next()) {
                            String fieldName = describeRs.getString("Field");
                            String fieldType = describeRs.getString("Type");

                            // Save table structure information to your database
                            DMPDataField dataField = new DMPDataField();
                            dataField.setData_table(dataTableNew);
                            dataField.setFieldName(fieldName);
                            dataField.setFieldType(fieldType);
                            dataField.setIsActivated(true);
                            dataField.setCreatedDate(new Date());
                            dataField.setModifiedDate(new Date());
                            dataField.setCreateBy("admin");
                            dataField.setUpdateBy("admin");
                            // Save TableStructure entity to database
                            dataFieldRepository.save(dataField);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error exception"));
                    }
                }
            }

            System.out.println("data table sau khi xoa-them ------ " + dataTableRepository.listTableName(dataSourceId));
        } else {
            Connection conn = ConnectDB.getConnection(
                    dataSourceInte.getUrl(),
                    dataSourceInte.getUsername(),
                    dataSourceInte.getPassword()
            );

            tb_of_dbB = dataTableRepository.listTableName(dataSourceId);

            // 1. Lấy danh sách bảng thực tế từ DB
            try (PreparedStatement pstmt = engine == DataSourceEngine.Microsoft_SQL_Server
                    ? conn.prepareStatement("SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_TYPE = 'BASE TABLE'")
                    : conn.prepareStatement("SHOW TABLES")) {

                ResultSet rs = pstmt.executeQuery();
                while (rs.next()) {
                    tb_of_dbA.add(rs.getString(1));
                }
                System.out.println("tb_of_dbA-------- " + tb_of_dbA);
                System.out.println("tb_of_dbB-------- " + tb_of_dbB);
            } catch (SQLException e) {
                e.printStackTrace();
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error exception"));
            }

            // 2. Tìm bảng mới
            for (String tableA : tb_of_dbA) {
                if (!tb_of_dbB.contains(tableA)) {
                    listTableNew.add(tableA);
                }
            }

            // 3. Tìm bảng cần xóa
            for (String tableB : tb_of_dbB) {
                if (!tb_of_dbA.contains(tableB)) {
                    listTableDelete.add(tableB);
                }
            }

            System.out.println("listTableNew------ " + listTableNew);
            System.out.println("listTableDelete------" + listTableDelete);

            // 4. Xóa bảng không còn tồn tại
            for (String tableName : listTableDelete) {
                List<DMPDataTable> dataTables = dataTableRepository.findByTableNameAndDataSourceId(tableName, dataSourceId);
                for (DMPDataTable dataTable : dataTables) {
                    try {
                        dataTableRepository.deleteById(dataTable.getDataTableID());
                    } catch (Exception e) {
                        e.printStackTrace();
                        return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error exception"));
                    }
                }
            }

            // 5. Thêm bảng mới
            for (String tableName : listTableNew) {
                System.out.println("tableNameNew ------- " + tableName);
                List<DMPDataTable> existingTables = dataTableRepository.findByTableNameAndDataSourceId(tableName, dataSourceId);
                if (existingTables.isEmpty()) {
                    try {
                        DMPDataTable dataTableNew = new DMPDataTable();
                        dataTableNew.setTableName(tableName);
                        dataTableNew.setActivated(true);
                        dataTableNew.setIsDelete(0L);
                        dataTableNew.setCreatedDate(new Date());
                        dataTableNew.setModifiedDate(new Date());
                        dataTableNew.setCreateBy("admin");
                        dataTableNew.setUpdateBy("admin");
                        dataTableNew.setData_source(dataSourceInte);
                        dataTableRepository.save(dataTableNew);

                        // 6. Lấy cấu trúc bảng
                        PreparedStatement describeStmt;
                        if (engine == DataSourceEngine.Microsoft_SQL_Server) {
                            describeStmt = conn.prepareStatement(
                                    "SELECT COLUMN_NAME, DATA_TYPE FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_NAME = ?"
                            );
                            describeStmt.setString(1, tableName);
                        } else {
                            describeStmt = conn.prepareStatement("DESCRIBE " + tableName);
                        }

                        ResultSet describeRs = describeStmt.executeQuery();
                        while (describeRs.next()) {
                            String fieldName, fieldType;
                            if (engine == DataSourceEngine.Microsoft_SQL_Server) {
                                fieldName = describeRs.getString("COLUMN_NAME");
                                fieldType = describeRs.getString("DATA_TYPE");
                            } else {
                                fieldName = describeRs.getString("Field");
                                fieldType = describeRs.getString("Type");
                            }

                            DMPDataField dataField = new DMPDataField();
                            dataField.setData_table(dataTableNew);
                            dataField.setFieldName(fieldName);
                            dataField.setFieldType(fieldType);
                            dataField.setIsActivated(true);
                            dataField.setCreatedDate(new Date());
                            dataField.setModifiedDate(new Date());
                            dataField.setCreateBy("admin");
                            dataField.setUpdateBy("admin");
                            dataFieldRepository.save(dataField);
                        }

                    } catch (Exception e) {
                        e.printStackTrace();
                        return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error exception"));
                    }
                }
            }

            System.out.println("data table sau khi xoa-them ------ " + dataTableRepository.listTableName(dataSourceId));
        }

        return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "SUCCESS"));
    }


    @Transactional
    public void updateES(Long id) {
        try {
            logger.info("Update ES start");
            //Get old data
            DataSourceInte dataSourceInte = dataSourceInteRepository.getById(id);
            //Add all new ES
            DataSourceInsertDto dto = new DataSourceInsertDto();
            dto.setEngine(DataSourceEngine.Elasticsearch);
            dto.setUrl(dataSourceInte.getUrl());
            dto.setType(dataSourceInte.getType());
            insertES(dto);
            List<Long> dataTableId = dataTableRepository.findIdsByDataSourceId(id);
            //delete data field
            dataFieldRepository.deleteByDataSourceIds(dataTableId);
            //delete data table
            dataTableRepository.deleteByDataSource(id);
            //delete data source
            dataSourceInteRepository.deleteById(id);
        } catch (Exception e) {
            System.err.println("Lỗi lấy danh sách index: " + e.getMessage());
        }
    }

    @Transactional
    public void insertES(DataSourceInsertDto dto) throws URISyntaxException {
        try {
            logger.info("Inser new ES start");
            DataSourceInte dataSourceInte = new DataSourceInte();
            DataSourceEngine engine = null;
            URI uri = new URI(dto.getUrl());
            String host = uri.getHost();
            int port = uri.getPort();
            //Save data source
            //url: http://10.2.22.171:9200
            dataSourceInte.setEngine(DataSourceEngine.Elasticsearch);
            dataSourceInte.setCreateBy("admin");
            dataSourceInte.setCreate_time(new Date());
            dataSourceInte.setType(dto.getType());
            dataSourceInte.setName(dto.getName());
            dataSourceInte.setUrl(dto.getUrl());
            dataSourceInteRepository.save(dataSourceInte);
            //Save data table
            String url = dto.getUrl() + "/_cat/indices";
            List<String> indices = getIndices(url);
            for (String indexName : indices) {
                DMPDataTable dataTable = new DMPDataTable();
                dataTable.setTableName(indexName);
                dataTable.setActivated(true);
                dataTable.setIsDelete(0L);
                dataTable.setCreatedDate(new Date());
                dataTable.setModifiedDate(new Date());
                dataTable.setCreateBy("admin");
                dataTable.setUpdateBy("admin");
                dataTable.setDescription("Index Name Elaticsearch");
                dataTable.setData_source(dataSourceInte);
                dataTableRepository.save(dataTable);
                //Save data data field
                Map<String, String> schema = getElasticsearchSchema(host, port, indexName);
                for (Map.Entry<String, String> entry : schema.entrySet()) {
                    DMPDataField dataField = new DMPDataField();
                    dataField.setData_table(dataTable);
                    dataField.setFieldName(entry.getKey());
                    dataField.setFieldType(entry.getValue());
                    dataField.setIsActivated(true);
                    dataField.setCreatedDate(new Date());
                    dataField.setModifiedDate(new Date());
                    dataField.setCreateBy("admin");
                    dataField.setUpdateBy("admin");
                    dataFieldRepository.save(dataField);
                }
            }
        }catch (Exception e){
            logger.info("error: "+e);
        }

    }

    public static List<Map<String, Object>> getIndexDataWithPagination(String esUrl, String indexName, int page, int size) {
        List<Map<String, Object>> results = new ArrayList<>();
        int totalRecords = 0;
        int totalPages = 0;

        try {
            // Tính toán from (offset) dựa trên page và size
            int from = (page) * size; // Vì page bắt đầu từ 1

            // Xây dựng URL Elasticsearch query với phân trang
            String url_raw = esUrl + "/" + indexName + "/_search?size=" + size + "&from=" + from;
            URL url = new URL(url_raw);

            // Kết nối HTTP
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            // Đọc dữ liệu từ response
            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();

            // Parse JSON response
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode jsonResponse = objectMapper.readTree(response.toString());

            // 🔹 Lấy tổng số bản ghi
            JsonNode totalNode = jsonResponse.path("hits").path("total").path("value");
            if (totalNode.isNumber()) {
                totalRecords = totalNode.asInt();
            }

            // 🔹 Tính tổng số trang
            totalPages = (int) Math.ceil((double) totalRecords / size);
            pageES = totalPages;
            sizeES = totalRecords;
            // 🔹 Lấy danh sách hits (documents)
            JsonNode hits = jsonResponse.path("hits").path("hits");
            if (hits.isArray()) {
                for (JsonNode doc : hits) {
                    Map<String, Object> docData = new HashMap<>();
                    JsonNode source = doc.path("_source");

                    // Lặp qua tất cả các field trong _source
                    source.fields().forEachRemaining(entry -> {
                        docData.put(entry.getKey(), entry.getValue().asText());
                    });

                    results.add(docData);
                }
            }

        } catch (Exception e) {
            System.err.println("❌ Error: " + e.getMessage());
        }
        return results;
    }
}
