package bkav.com.springboot.services.impl.DataSource;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.config.EnableTenantFilter;
import bkav.com.springboot.models.Dto.DataSourceDto.*;
import bkav.com.springboot.models.Dto.ResponseMess;
import bkav.com.springboot.models.Entities.ActivityLog;
import bkav.com.springboot.models.Entities.DataSource.DMPDataField;
import bkav.com.springboot.models.Entities.DataSource.DMPDataTable;
import bkav.com.springboot.models.Entities.DataSource.DataSourceInte;
import bkav.com.springboot.models.Entities.Tenant;
import bkav.com.springboot.models.Enum.DataSourceEngine;
import bkav.com.springboot.payload.util.Pagination;
import bkav.com.springboot.repository.ActivityLogRepository;
import bkav.com.springboot.repository.DataSource.DMPDataFieldRepository;
import bkav.com.springboot.repository.DataSource.DataSourceInteRepository;
import bkav.com.springboot.repository.DataSource.DMPDataTableRepository;
import bkav.com.springboot.repository.TenantRepository;
import bkav.com.springboot.services.ActivityLogService;
import bkav.com.springboot.services.DataSource.DataSourceInteService;
//import co.elastic.clients.elasticsearch.ElasticsearchClient;
//import co.elastic.clients.elasticsearch._types.mapping.Property;
//import co.elastic.clients.elasticsearch.core.InfoResponse;
//import co.elastic.clients.elasticsearch.indices.GetMappingResponse;
//import co.elastic.clients.json.jackson.JacksonJsonpMapper;
//import co.elastic.clients.transport.rest_client.RestClientTransport;
import bkav.com.springboot.tenant.TenantContextHolder;
import org.apache.http.HttpHost;
import org.elasticsearch.client.RestClient;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.sql.*;
import java.util.Date;
import java.util.*;

@Service
public class DataSourceInteServiceImpl implements DataSourceInteService {
    @Autowired
    ModelMapper modelMapper;

    @Autowired
    private ActivityLogService activityLogService;

    @Autowired
    private DataSourceInteRepository dataSourceRepository;
//    @Autowired
//    private QueryRepository queryRepository;

//    @Autowired
//    private DataServiceRepository dataServiceRepository;

    @Autowired
    private ActivityLogRepository activityLogRepository;

    @Autowired
    private DMPDataTableRepository dataTableRepository;

    @Autowired
    private DMPDataFieldRepository dataFieldRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final Logger logger = LoggerFactory.getLogger(DataSourceInteServiceImpl.class);
    @Autowired
    private TenantRepository tenantRepository;

    private DataSourceGetDto convertToDto(DataSourceInte dataSource) {
        DataSourceGetDto dataSourceGetDto = modelMapper.map(dataSource, DataSourceGetDto.class);
        return dataSourceGetDto;
    }

    private DataSourceInte convertToEntity(DataSourceInsertDto dto) {
        DataSourceInte datasource = modelMapper.map(dto, DataSourceInte.class);
        return datasource;
    }

    @Override
    @EnableTenantFilter
    public Object getList(Long id, String name, int pageIdx, int pageSize, String ip) {
        String content = "admin data source get list";
        int type = 1;
        try {
            Pageable paging = PageRequest.of(pageIdx, pageSize);
            Optional<DataSourceInte> listOpt;
            // list dto response
            List<DataSourceGetDto> listDto;
            List<DataSourceInteGetlistDto> list_resultDto = new ArrayList<>();
            // dto response
            DataSourceGetDto dto = new DataSourceGetDto();
            // xet cac truong hop id , name voi null
            if (id != null) {
                listOpt = dataSourceRepository.findById(id);
                if (!listOpt.isPresent()) {
                    ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "GET");
                    activityLogRepository.save(activityLogSave);
                    return ResponseHelper.getResponse(new ArrayList<>(), 0, HttpStatus.OK);
//                    return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST,new ResponseMess(0,"KHONG TIM THAY ID NAY"));
                } else {
                    if (name != null) {
                        if (listOpt.get().getName().equals(name)) {
                            dto = convertToDto(listOpt.get());
                        } else {
                            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "GET");
                            activityLogRepository.save(activityLogSave);
                            return ResponseHelper.getResponse(new ArrayList<>(), 0, HttpStatus.OK);
//                            return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST,new ResponseMess(0,"KHONG TIM THAY NAME VA ID NAY"));
                        }
                    } else {
                        dto = convertToDto(listOpt.get());
                    }
                    ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "GET");
                    activityLogRepository.save(activityLogSave);
//                    String url = dto.getUrl();
//                    String[] parts = url.replace("jdbc:mysql://", "").split("[:/]");
//                    dto.setHost(parts[0]);
//                    dto.setPort(parts[1]);
//                    dto.setDatabase(parts[2]);
                    return ResponseHelper.getResponse(dto, Pagination.TOTAL_PAGE_DEFAULT, HttpStatus.OK);
                }
            }
            else {
                Page<DataSourceInte> pageSource;
                if (name != null) {
                    pageSource = dataSourceRepository.findAllByNameQL(TenantContextHolder.getTenantId() , name, paging);
                    if (pageSource.getTotalElements() == 0) {
                        ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "GET");
                        activityLogRepository.save(activityLogSave);
                        return ResponseHelper.getResponse(new ArrayList<>(), 0, HttpStatus.OK);
//                        return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST,new ResponseMess(0,"KHONG TIM THAY NAME NAY"));
                    }
                    listDto = getPagingForDto(pageSource);
                    for (int i = 0; i < listDto.size(); i++) {
                        DataSourceInteGetlistDto dataSourceInteGetlistDto = new DataSourceInteGetlistDto();
                        dataSourceInteGetlistDto.setId(listDto.get(i).getId());
                        dataSourceInteGetlistDto.setName(listDto.get(i).getName());
                        dataSourceInteGetlistDto.setEngine(listDto.get(i).getEngine());
                        dataSourceInteGetlistDto.setDriver(listDto.get(i).getDriver());
                        dataSourceInteGetlistDto.setUrl(listDto.get(i).getUrl());
                        dataSourceInteGetlistDto.setDbName(listDto.get(i).getUrl());
                        dataSourceInteGetlistDto.setUsername(listDto.get(i).getUsername());
                        dataSourceInteGetlistDto.setTypeInt(listDto.get(i).getType());
                        dataSourceInteGetlistDto.setPassword(listDto.get(i).getPassword());
                        dataSourceInteGetlistDto.setDataSource_type(listDto.get(i).getDataSource_type());

                        String url = listDto.get(i).getUrl();
                        String[] parts = url.replace("jdbc:mysql://", "").split("[:/]");

                        if (listDto.get(i).getType() == 0) {
                            dataSourceInteGetlistDto.setType("RDBMS");
                            list_resultDto.add(dataSourceInteGetlistDto);
                        }
                        if (listDto.get(i).getType() == 1) {
                            dataSourceInteGetlistDto.setType("MonggoDB");
                            list_resultDto.add(dataSourceInteGetlistDto);
                        }
                        if (listDto.get(i).getType() == 2) {
                            dataSourceInteGetlistDto.setType("CSV");
                            list_resultDto.add(dataSourceInteGetlistDto);
                        }
                        if (listDto.get(i).getType() == 3) {
                            dataSourceInteGetlistDto.setType("Carbon Datasource");
                            list_resultDto.add(dataSourceInteGetlistDto);
                        }
                    }
                }
                else {
                    // Tra ve danh sach theo phan trang
                    pageSource = dataSourceRepository.findAll(paging);
                    listDto = getPagingForDto(pageSource);
                    // Convert type
                    for (int i = 0; i < listDto.size(); i++) {
                        DataSourceInteGetlistDto dataSourceInteGetlistDto = new DataSourceInteGetlistDto();
                        dataSourceInteGetlistDto.setId(listDto.get(i).getId());
                        dataSourceInteGetlistDto.setName(listDto.get(i).getName());
                        dataSourceInteGetlistDto.setEngine(listDto.get(i).getEngine());
                        dataSourceInteGetlistDto.setDriver(listDto.get(i).getDriver());
                        dataSourceInteGetlistDto.setUrl(listDto.get(i).getUrl());
                        dataSourceInteGetlistDto.setDbName(getLastPart(listDto.get(i).getUrl()));
                        dataSourceInteGetlistDto.setUsername(listDto.get(i).getUsername());
                        dataSourceInteGetlistDto.setPassword(listDto.get(i).getPassword());
                        dataSourceInteGetlistDto.setDataSource_type(listDto.get(i).getDataSource_type());
//                        dataSourceInteGetlistDto.setService(listDto.get(i).getService());
                        dataSourceInteGetlistDto.setTypeInt(listDto.get(i).getType());
//                        dataSourceInteGetlistDto.setQueries(listDto.get(i).getQueries());
                        String url = listDto.get(i).getUrl();
                        String[] parts = url.replace("jdbc:mysql://", "").split("[:/]");
                        if (listDto.get(i).getType() == 0) {
                            dataSourceInteGetlistDto.setType("RDBMS");
                            list_resultDto.add(dataSourceInteGetlistDto);
                        }
                        if (listDto.get(i).getType() == 1) {
                            dataSourceInteGetlistDto.setType("MonggoDB");
                            list_resultDto.add(dataSourceInteGetlistDto);
                        }
                        if (listDto.get(i).getType() == 2) {
                            dataSourceInteGetlistDto.setType("CSV");
                            list_resultDto.add(dataSourceInteGetlistDto);
                        }
                        if (listDto.get(i).getType() == 3) {
                            dataSourceInteGetlistDto.setType("Carbon Datasource");
                            list_resultDto.add(dataSourceInteGetlistDto);
                        }
                        if (listDto.get(i).getType() == 4) {
                            dataSourceInteGetlistDto.setType("Elasticsearch");
                            list_resultDto.add(dataSourceInteGetlistDto);
                        }
                    }
                }
                ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "GET");
                activityLogRepository.save(activityLogSave);
                return ResponseHelper.getResponses(list_resultDto, pageSource.getTotalElements(), pageSource.getTotalPages(), HttpStatus.OK);
            }
        } catch (Exception e) {
            logger.error("error" + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error excepted"));
        }
    }

    @Override
    public ResponseEntity<?> insert(DataSourceInsertDto dto, String ip) {
        String content = "admin data source insert";
        int type = 1;
        try {
            // To Do
            DataSourceInte dataSourceInte;
            DataSourceEngine engine = null;
            logger.info("1 sssssss");

            dataSourceInte = convertToEntity(dto);
            Tenant tenant = tenantRepository.findById(TenantContextHolder.getTenantId())
                    .orElseThrow(() -> new RuntimeException("Tenant not found"));
            dataSourceInte.setTenant(tenant);
            dataSourceInte.setCreateBy("admin");
            dataSourceInte.setCreate_time(new Date());
            logger.info("Check service");


            dataSourceRepository.save(dataSourceInte);
            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.CREATED, new ResponseMess(0, "INSERT SUCCESSFULLY"));

        } catch (Exception e) {
            logger.error("error" + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error excepted"));
        }
    }

    @Transactional
    @Override
    public ResponseEntity<?> insertDataSource(DataSourceInsertDto dto, String ip) {
        String content = "admin data source insert single";
        int type = 1;
        Connection conn = null;



        try {
            List<DataSourceInte> dataSourceInteList = dataSourceRepository.findAllByUrlandTenant(TenantContextHolder.getTenantId(),dto.getUrl());
            if(dataSourceInteList.size()>0){
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Nguồn dữ liệu đã tồn tại"));
            }

            // To Do
            DataSourceInte dataSourceInte = new DataSourceInte();
            DataSourceEngine engine = null;
            //ES
            if (dto.getEngine().equals(DataSourceEngine.Elasticsearch)) {
                logger.info("Engine: Elasticsearch Start");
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
                Tenant tenant = tenantRepository.findById(TenantContextHolder.getTenantId())
                        .orElseThrow(() -> new RuntimeException("Tenant not found"));
                dataSourceInte.setTenant(tenant);
                dataSourceRepository.save(dataSourceInte);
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
                    dataTable.setTenant(tenant);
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
                        dataField.setTenant(tenant);
                        dataFieldRepository.save(dataField);
                    }
                }
            } else {
                dataSourceInte = convertToEntity(dto);
                logger.info("Check service");
                dataSourceInte.setCreateBy("admin");
                dataSourceInte.setCreate_time(new Date());
                Tenant tenant = tenantRepository.findById(TenantContextHolder.getTenantId())
                        .orElseThrow(() -> new RuntimeException("Tenant not found"));
                dataSourceInte.setTenant(tenant);
                dataSourceRepository.save(dataSourceInte);

                String url = dataSourceInte.getUrl();
                Class.forName("com.mysql.cj.jdbc.Driver");
                conn = DriverManager.getConnection(url, dto.getUsername(), dto.getPassword());

                dataSourceRepository.save(dataSourceInte);

                String query = "SHOW TABLES";
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query);

                while (rs.next()) {
                    String tableName = rs.getString(1);

                    DMPDataTable dataTable = new DMPDataTable();
                    dataTable.setTableName(tableName);
                    dataTable.setActivated(true);
                    dataTable.setIsDelete(0L);
                    dataTable.setCreatedDate(new Date());
                    dataTable.setModifiedDate(new Date());
                    dataTable.setCreateBy("admin");
                    dataTable.setUpdateBy("admin");
                    dataTable.setData_source(dataSourceInte);
                    dataTable.setTenant(tenant);
                    dataTableRepository.save(dataTable);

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
                        dataField.setData_table(dataTable);
                        dataField.setFieldName(fieldName);
                        dataField.setFieldType(fieldType);
                        dataField.setIsActivated(true);
                        dataField.setCreatedDate(new Date());
                        dataField.setModifiedDate(new Date());
                        dataField.setCreateBy("admin");
                        dataField.setUpdateBy("admin");
                        dataField.setTenant(tenant);
                        // Save TableStructure entity to database
                        dataFieldRepository.save(dataField);
                    }
                }
            }

            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.CREATED, new ResponseMess(0, "INSERT SUCCESSFULLY"));

        } catch (Exception e) {
            logger.error("error" + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Thông tin nguồn dữ liệu không hợp lệ"));
        }
    }

    public ResponseEntity<?> testConnection(TestConnectionDSDto dto) {
        Connection conn = null;
        String content = "admin data source test connection";
        int type = 1;
        try {
            if (dto.getTestcon_type() == 1) { // MySQL
                Class.forName("com.mysql.cj.jdbc.Driver");
                String url = "jdbc:mysql://" + dto.getHost() + ":" + dto.getPort()
                        + "/" + dto.getDatabaseName();
                conn = DriverManager.getConnection(url, dto.getUsername(), dto.getPassword());
                logger.info("Connect successfully!");
                logger.info("url: " + url);
            } else if (dto.getTestcon_type() == 2) { // PostgreSQL
                Class.forName("org.postgresql.Driver");
                String url = "jdbc:postgresql://" + dto.getHost() + ":" + dto.getPort()
                        + "/" + dto.getDatabaseName();
                conn = DriverManager.getConnection(url, dto.getUsername(), dto.getPassword());
                logger.info("Connect successfully!");
                logger.info("url: " + url);
            } else if (dto.getTestcon_type() == 3) { // Elasticsearch
//                RestClient restClient = RestClient.builder(new HttpHost(dto.getHost(), Integer.parseInt(String.valueOf(dto.getPort())), "http")).build();
//                RestClientTransport transport = new RestClientTransport(restClient, new JacksonJsonpMapper());
//                ElasticsearchClient esClient = new ElasticsearchClient(transport);
//
//                InfoResponse info = esClient.info();
//                logger.info("Connected to Elasticsearch: " + info.clusterName());
            } else if (dto.getTestcon_type() == 4) {
                SqlServerConnectionRequest request = new SqlServerConnectionRequest();
                request.setHost(dto.getHost());
                request.setPort(dto.getPort());
                request.setDatabase(dto.getDatabaseName());
                request.setUsername(dto.getUsername());
                request.setPassword(dto.getPassword());
                String jdbcUrl = String.format(
                        "jdbc:sqlserver://%s:%d;databaseName=%s;encrypt=true;trustServerCertificate=true",
                        request.getHost(), request.getPort(), request.getDatabase()
                );

                try (
                        Connection con1 = DriverManager.getConnection(jdbcUrl, request.getUsername(), request.getPassword())
                ) {
                    return con1.isValid(2)
                            ? ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "CONNECT SUCCESFULLY"))
                            : ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "INVALID CONNECTION"));

                } catch (SQLException e) {
                    return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "FAIL CONNECTION"));
                }


            } else {
                ActivityLog activityLogSave = new ActivityLog(type, "127.0.0.1", 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLogSave);
                return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST, new ResponseMess(100, "Invalid database type"));
            }
            logger.info("connect successfully!");
            logger.info("host: " + dto.getHost());
            logger.info("port: " + dto.getPort());
            logger.info("database: " + dto.getDatabaseName());
            logger.info("username: " + dto.getUsername());
            logger.info("passs: " + dto.getPassword());
            ActivityLog activityLogSave = new ActivityLog(type, "127.0.0.1", 67L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "CONNECT SUCCESFULLY"));
        } catch (Exception ex) {
            logger.error("connect failure!");
            ex.printStackTrace();
            ActivityLog activityLogSave = new ActivityLog(0, "127.0.0.1", 67L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "FAIL CONNECTION"));
        }
    }

    @Override
    public ResponseEntity<?> update(DataSourceUpdateDto dto, String ip) {
        String content = "admin data source update";
        int type = 1;
        try {
            Long idDS = dto.getId();
            Optional<DataSourceInte> ds = dataSourceRepository.findById(idDS);
//            Optional<DataService> dataSer = dataServiceRepository.findById(dto.getDataservice());


            ds.get().setName(dto.getName());
            ds.get().setType(dto.getType());
            ds.get().setEngine(dto.getEngine());
            ds.get().setDriver(dto.getDriver());
            ds.get().setUrl(dto.getUrl());
            ds.get().setUsername(dto.getUsername());
            ds.get().setPassword(dto.getPassword());
            ds.get().setUpdateBy("admin");
            ds.get().setModify_time(new Date());
            dataSourceRepository.save(ds.get());
            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "PUT");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess
                    (HttpStatus.CREATED, new ResponseMess(0, "UPDATE SUCCESSFULLY"));
        } catch (Exception e) {
            logger.error("error" + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "PUT");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess
                    (HttpStatus.OK, new ResponseMess(50, "Error excepted"));
        }
    }


    @Override
    public ResponseEntity<?> updateSingle(DataSourceUpdateDto dto, String ip) {
        String content = "admin data source update single";
        int type = 1;
        try {
            Long idDS = dto.getId();
            Optional<DataSourceInte> ds = dataSourceRepository.findById(idDS);

            ds.get().setName(dto.getName());
            ds.get().setType(dto.getType());
            ds.get().setEngine(dto.getEngine());
            ds.get().setDriver(dto.getDriver());
            ds.get().setUrl(dto.getUrl());
            ds.get().setUsername(dto.getUsername());
            ds.get().setPassword(dto.getPassword());
            ds.get().setUpdateBy("admin");
            ds.get().setModify_time(new Date());
            dataSourceRepository.save(ds.get());
            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "PUT");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess
                    (HttpStatus.CREATED, new ResponseMess(0, "UPDATE SUCCESSFULLY"));
        } catch (Exception e) {
            logger.error("error" + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "PUT");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess
                    (HttpStatus.OK, new ResponseMess(50, "Error excepted"));
        }
    }

    @Override
    public ResponseEntity<?> delete(DeleteDto deleteDto, String ip) {
        String content = "admin data source delete";
        int type = 1;
        try {
            Long idDS = deleteDto.getId();
//            List<Query> queryList = queryRepository.findByDataSourceId(idDS);
//            for (int i = 0; i < queryList.size(); i++) {
//                queryRepository.deleteById(queryList.get(i).getId());
//            }
            dataSourceRepository.deleteById(idDS);
            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "DELETE");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess
                    (HttpStatus.CREATED, new ResponseMess(0, "DELETE SUCCESSFULLY"));
        } catch (Exception e) {
            logger.error("error" + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "DELETE");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess
                    (HttpStatus.OK, new ResponseMess(50, "Error excepted"));
        }
    }


    @Override
    @EnableTenantFilter
    public Object getListByDataService(Long id, int pageIdx, int pageSize, String ip) {
        String content = "admin data source get list by data service";
        int type = 1;
        try {
            List<DataSourceInte> dataSourceInteList = new ArrayList<>();
            Pageable paging = PageRequest.of(pageIdx, pageSize);
            Page<DataSourceInte> dataSourceIntes = dataSourceRepository.findByDataServiceId(id, TenantContextHolder.getTenantId(), paging);
            dataSourceInteList = dataSourceIntes.getContent();
            logger.info("get list datasourceinte contact success page: " + pageIdx + " size: " + pageSize);
            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponse(dataSourceInteList, dataSourceInteList.size() / pageSize, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("error" + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error excepted"));
        }
    }

    @Override
    @EnableTenantFilter
    public Object getByDataSourceId(Long id, String ip) {
        String content = "admin data source get datasource by id";
        try {
            Optional<DataSourceInte> dataSourceInte = dataSourceRepository.findById(id);
            logger.info("get datasourceinte success");
            ActivityLog activityLogSave = new ActivityLog(1, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponse(dataSourceInte, 1, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error excepted"));
        }
    }


    private List<DataSourceGetDto> getPagingForDto(Page<DataSourceInte> pageSource) {
        List<DataSourceGetDto> listDto = new ArrayList<>();
        List<DataSourceInte> list = pageSource.getContent();
        for (DataSourceInte d : list) {
            DataSourceGetDto dataSourceGetDto = convertToDto(d);
            listDto.add(dataSourceGetDto);
        }
        return listDto;
    }

    public String getLastPart(String input) {
        String[] parts = input.split("/");
        return parts[parts.length - 1];
    }

    public static Map<String, String> getElasticsearchSchema(String host, int port, String indexName) {
        Map<String, String> schema = new HashMap<>();
        try {
            // Kết nối Elasticsearch
            RestClient restClient = RestClient.builder(new HttpHost(host, port, "http")).build();
//            RestClientTransport transport = new RestClientTransport(restClient, new JacksonJsonpMapper());
//            ElasticsearchClient esClient = new ElasticsearchClient(transport);
//
//            // Lấy mapping của index cụ thể
//            GetMappingResponse response = esClient.indices().getMapping(m -> m.index(indexName));

            // Kiểm tra nếu index tồn tại
//            if (!response.result().containsKey(indexName)) {
//                System.out.println("⚠ Index '" + indexName + "' không tồn tại!");
//                return schema;
//            }
//
//            // Lấy mapping của index
//            Map<String, Property> properties = response.result().get(indexName).mappings().properties();
//            if (properties != null) {
//                properties.forEach((field, property) -> {
//                    // Lấy kiểu dữ liệu của cột
//                    String fieldType = property._kind().jsonValue();
//                    schema.put(field, fieldType);
//                });
//            }

            // Đóng kết nối
            restClient.close();
        } catch (IOException e) {
            System.err.println("❌ Error: " + e.getMessage());
        }

        return schema;
    }

    public static List<String> getIndices(String esUrl) {
        List<String> indices = new ArrayList<>();
        try {
            String url_raw = esUrl;
            URL url = new URL(url_raw);

            // Mở kết nối HTTP
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            // Đọc dữ liệu từ response
            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            String line;

            while ((line = reader.readLine()) != null) {
                String[] columns = line.trim().split("\\s+"); // Tách dữ liệu theo khoảng trắng
                if (columns.length > 2) {
                    indices.add(columns[2]); // Cột thứ 3 chứa tên index
                }
            }
            reader.close();
        } catch (IOException e) {
            System.err.println("Lỗi lấy danh sách index: " + e.getMessage());
        }
        return indices;
    }

}
