package bkav.com.springboot.services.impl;


import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.config.EnableTenantFilter;
import bkav.com.springboot.mapper.DomainMapper;
import bkav.com.springboot.mapper.WorkspaceMapper;
import bkav.com.springboot.models.DomainMapRequest;
import bkav.com.springboot.models.Dto.*;
import bkav.com.springboot.models.Dto.GlossaryDto.*;
import bkav.com.springboot.models.Dto.Tag.TagRemoveDataDto;
import bkav.com.springboot.models.Entities.*;
import bkav.com.springboot.models.Entities.DataSource.DataSourceInte;
import bkav.com.springboot.models.Enum.AssetType;
import bkav.com.springboot.models.Enum.FactoryType;
import bkav.com.springboot.payload.response.MessageResponse;
import bkav.com.springboot.payload.util.Message;
import bkav.com.springboot.payload.util.Status;
import bkav.com.springboot.repository.*;
import bkav.com.springboot.repository.DataSource.DataSourceInteRepository;
import bkav.com.springboot.services.DomainService;
import bkav.com.springboot.tenant.TenantContextHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.PersistenceException;
import javax.validation.ConstraintViolationException;
import java.sql.Statement;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DomainServiceImpl implements DomainService {

    private static final Logger logger = LoggerFactory.getLogger(DomainServiceImpl.class);

    @Autowired
    private DataSourceInteRepository dataSourceInteRepository;
    @Autowired
    private DashbroardsRepository dashbroardsRepository;
    @Autowired
    private AppsRepository appsRepository;
    @Autowired
    private DatawarehouseRepository datawarehouseRepository;

    private final DomainRepository domainRepository;
    private final TenantRepository tenantRepository;
    private final ActivityLogRepository activityLogRepository;
    private final DomainManageRepository domainManageRepository;
    @Autowired
    private DataFactoryRepository dataFactoryRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    public DomainServiceImpl(DomainRepository domainRepository,
                             TenantRepository tenantRepository,
                             ActivityLogRepository activityLogRepository,
                             DomainManageRepository domainManageRepository) {
        this.domainRepository = domainRepository;
        this.tenantRepository = tenantRepository;
        this.activityLogRepository = activityLogRepository;
        this.domainManageRepository = domainManageRepository;
    }

    private static final String SQL_INS_APP         = "INSERT IGNORE INTO gvn_domain_manage_app (domain_manage_id, app_id) VALUES (?, ?)";
    private static final String SQL_INS_DASHBOARD   = "INSERT IGNORE INTO gvn_domain_manage_dashboard (domain_manage_id, dashboard_id) VALUES (?, ?)";
    private static final String SQL_INS_DATAWH      = "INSERT IGNORE INTO gvn_domain_manage_datawarehouse (domain_manage_id, datawarehouse_id) VALUES (?, ?)";
    private static final String SQL_INS_DATASOURCE  = "INSERT IGNORE INTO gvn_domain_manage_datasourceinte (domain_manage_id, datasourceinte_id) VALUES (?, ?)";
    private static final String SQL_INS_DATAFACTORY = "INSERT IGNORE INTO gvn_domain_manage_datafactory (domain_manage_id, datafactory_id) VALUES (?, ?)";


    private static final String SQL_DEL_APP_BY_PK =
            "DELETE FROM gvn_domain_manage_app WHERE domain_manage_id=? AND id=?";
    private static final String SQL_DEL_DASHBOARD_BY_PK =
            "DELETE FROM gvn_domain_manage_dashboard WHERE domain_manage_id=? AND id=?";
    private static final String SQL_DEL_DATAWH_BY_PK =
            "DELETE FROM gvn_domain_manage_datawarehouse WHERE domain_manage_id=? AND id=?";
    private static final String SQL_DEL_DATASOURCE_BY_PK =
            "DELETE FROM gvn_domain_manage_datasourceinte WHERE domain_manage_id=? AND id=?";
    private static final String SQL_DEL_DATAFACT_BY_PK =
            "DELETE FROM gvn_domain_manage_datafactory WHERE domain_manage_id=? AND id=?";


    @Override
    @Transactional
    public ResponseEntity<?> insertDomain(DomainInsertDto dto, String ip) {
        String content = "admin domain insert";
        int type = 1;
        try {
            logger.info("Start insertDomain");

            // Kiểm tra domain name tồn tại
            if (domainRepository.existsByName(dto.getName())) {
                activityLogRepository.save(new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST"));
                return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST,
                        new ResponseMess(0, dto.getName() + " Tên đã tồn tại"));
            }

//            Tenant tenant = new Tenant();
//            tenant = tenantRepository.findById(TenantContextHolder.getTenantId())
//                    .orElseThrow(() -> new RuntimeException("Tenant not found with ID: " + TenantContextHolder.getTenantId()));

            // 🔹 Tạo DomainManage
            DomainManage domainManage = new DomainManage();
//            domainManage.setTenant(tenant);

            // 🔹 Tạo Domain
            Domain domain = new Domain();
            domain.setName(dto.getName());
            domain.setDescription(dto.getDescription());
            domain.setCreatedDate(new Date());
            domain.setModifiedDate(new Date());
//            domain.setTenant(tenant);

            // Gắn quan hệ 1-1
            domain.setDomainManage(domainManage);
            domainManage.setDomain(domain);

            // 🔹 Lưu cả 2
            domainManageRepository.save(domainManage);
            domainRepository.save(domain);

            activityLogRepository.save(new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST"));
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "INSERT SUCCESSFULLY"));

        } catch (Exception e) {
            logger.error("❌ Error: " + e.getMessage(), e);
            activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST"));
            return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR,
                    new ResponseMess(50, "Error occurred"));
        }
    }


    @Override
    @Transactional
    public ResponseEntity<?> updateDomain(DomainUpdateDTO dto, String ip) {
        String content = "admin domain update";
        int type = 1;
        try {
            logger.info("Start updateDomain, id = {}", dto.getDomainId());

            // Tìm domain
            Domain domain = domainRepository.findById(dto.getDomainId()).orElse(null);
            if (domain == null) {
                activityLogRepository.save(new ActivityLog(type, ip, 67L, "admin", content, new Date(), "PUT"));
                return ResponseHelper.getResponseSearchMess(HttpStatus.NOT_FOUND, new ResponseMess(0, "Domain ID " + dto.getDomainId() + " not found"));
            }
            // Cập nhật dữ liệu
            if (dto.getName() != null && !dto.getName().equals(domain.getName())) {
                // Nếu đổi tên domain thì kiểm tra trùng
                if (domainRepository.existsByName(dto.getName())) {
                    return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST, new ResponseMess(0, "Domain name already exists"));
                }
                domain.setName(dto.getName());
            }
            if (dto.getDescription() != null) {
                domain.setDescription(dto.getDescription());
            }
//            domain.setActived(dto.isActived());
            domain.setModifiedDate(new Date());

            domainRepository.save(domain);
            activityLogRepository.save(new ActivityLog(type, ip, 67L, "admin", content, new Date(), "PUT"));
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "UPDATE SUCCESSFULLY")
            );

        } catch (Exception e) {
            logger.error("❌ Error: " + e.getMessage(), e);
            activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "PUT"));
            return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR, new ResponseMess(50, "Error occurred")
            );
        }
    }



    @Override
    @Transactional
    public ResponseEntity<?> delete(DeleteDto deleteDto, String ip) {
        String content = "admin department delete";
        int type = 1;
        try {
            Optional<Domain> domainOpt = domainRepository.findById(Long.valueOf(deleteDto.getId()));
            if (!domainOpt.isPresent()) {
                logger.info("department not exits id: " + deleteDto.getId());
                activityLogRepository.save(new ActivityLog(type, ip, 67L, "admin", content, new Date(), "DELETE"));
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK,
                        new ResponseMess(50, "DepartmentId not exists"));
            }

            Domain domain = domainOpt.get();
            DomainManage dm = domain.getDomainManage();

            if (dm != null) {
                // set null quan hệ để không cascade delete
//                if (dm.getApps() != null) {
//                    dm.getApps().forEach(app -> app.setDomainManage(null));
//                }
//                if (dm.getDashbroards() != null) {
//                    dm.getDashbroards().forEach(d -> d.setDomainManage(null));
//                }
//                if (dm.getDataFactories() != null) {
//                    dm.getDataFactories().forEach(df -> df.setDomainManage(null));
//                }
//                if (dm.getDatawarehouses() != null) {
//                    dm.getDatawarehouses().forEach(dw -> dw.setDomainManage(null));
//                }
//                if (dm.getDataSourceIntes() != null) {
//                    dm.getDataSourceIntes().forEach(ds -> ds.setDomainManage(null));
//                }

                // save để update domain_manage_id = null
                domainManageRepository.save(dm);
                domain.setDomainManage(null);
            }

            // xóa domain
            domainRepository.delete(domain);
            if (dm != null) {
                domainManageRepository.delete(dm);
            }

            logger.info("delete success department id: " + deleteDto.getId());
            activityLogRepository.save(new ActivityLog(type, ip, 67L, "admin", content, new Date(), "DELETE"));
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "SUCCESS"));

        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "DELETE"));
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error exception"));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<?> getListDomains(Long id, String name, int pageIdx, int pageSize, String ip) {
        int type = 1;
        String content = "admin get list start";

        try {
            // phòng thủ tham số
            int safePageIdx = Math.max(0, pageIdx);
            int safePageSize = Math.min(Math.max(1, pageSize), 1000);
            Pageable paging = PageRequest.of(safePageIdx, safePageSize, Sort.by(Sort.Direction.DESC, "id"));

            String tenantId = TenantContextHolder.getTenantId();
            String safeName = (name == null || name.trim().isEmpty()) ? null : name.trim();

            // 1 query phân trang + EAGER OneToOne (workspaceManage)
            Page<Domain> page = domainRepository.page(id, safeName, tenantId, paging);

            // Khi mapper truy cập các collection LAZY, Hibernate sẽ batch theo default_batch_fetch_size
            List<DomainDto> results = page.getContent().stream()
                    .map(DomainMapper::toDto)
                    .collect(Collectors.toList());

            logger.info("get list workspace success page: {} size: {}", safePageIdx, safePageSize);

            return ResponseHelper.getResponses(
                    results,
                    page.getTotalElements(),
                    page.getTotalPages(),
                    HttpStatus.OK
            );

        } catch (Exception e) {
            logger.error("get list workspace error", e);
            activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET"));
            return ResponseEntity.badRequest()
                    .body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }



//    @Override
//    @EnableTenantFilter
//    public ResponseEntity<?> getList(String name, String ip) {
//        final int type = 1;
//        final String content = "admin get list glossary start";
//
//        try {
//            String searchName = (name == null || name.trim().isEmpty()) ? null : name.trim();
//
//            List<Domain> glossaryPage;
//
//            if (searchName == null) {
//                logger.info("All glossary (no name filter), tenantId={}", TenantContextHolder.getTenantId());
//                activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET"));
//                glossaryPage = domainRepository.findAll();
//            } else {
//                logger.info("Search glossary by name='{}', tenantId={}", searchName, TenantContextHolder.getTenantId());
//                glossaryPage = domainRepository.findGlossary(searchName, TenantContextHolder.getTenantId());
//            }
//
//            // Map sang DTO
//            List<DomeinResponseDTO> dtoList = glossaryPage
//                    .stream()
//                    .map(this::mapToDomeinResponseDTO)
//                    .collect(Collectors.toList());
//
//            activityLogRepository.save(new ActivityLog(type, ip, 67L, "admin", content, new Date(), "GET"));
//
//            return ResponseHelper.buildResponse(
//                    dtoList,
////                    glossaryPage.getTotalElements(),
////                    glossaryPage.getTotalPages(),
//                    HttpStatus.OK
//            );
//
//        } catch (Exception e) {
//            logger.error("error: ", e);
//            activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET"));
//            return ResponseEntity.badRequest()
//                    .body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
//        }
//    }




    @Override
    public ResponseEntity<?> getSearch(Long id, String keyword, String ip, int page, int pageSize) {
        String content = "admin get list workspace manage";
        try {
            String keywordLower = Optional.ofNullable(keyword).orElse("").toLowerCase();

            if (id != null) {
                // Lọc theo ID
                Optional<Domain> domainManageOpt = domainRepository.findById(id);
                if (!domainManageOpt.isPresent()) {

                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(new ResponseMess(404, "DomainManage not found"));
                }

                DomainDto domain = DomainMapper.toDto(domainManageOpt.get()) ;

                DomainManageDto domainManageDto = filterDomain(domain.getDomainManageDto(), keywordLower);
                domain.setDomainManageDto(domainManageDto);
                return ResponseHelper.buildResponse(domain,HttpStatus.OK);
            } else {
                // Không có ID -> trả về danh sách phân trang
                Page<DomainManage> pageResult = domainManageRepository.findAll(
                        PageRequest.of(page, pageSize)
                );

                List<DomainManageDto> results = pageResult.getContent().stream()
                        .map(DomainMapper::toManageDto)
                        .map(dto -> filterDomainManageDto(dto, keywordLower))
                        .collect(Collectors.toList());

                return ResponseHelper.getResponses(results, pageResult.getTotalElements(), pageResult.getTotalPages(), HttpStatus.OK);
            }
            } catch (Exception e) {
            logger.error("Error in getlist: {}", e.getMessage(), e);
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "DELETE");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.buildResponse(null,HttpStatus.OK);
        }
    }
    private DomainManageDto filterDomainManageDto(DomainManageDto dto, String keyword) {
        if (dto == null || keyword == null || keyword.isEmpty()) {
            return dto;
        }

        String kw = keyword.toLowerCase();

        // Lọc Apps
        if (dto.getApps() != null && !dto.getApps().isEmpty()) {
            dto.setApps((Set<bkav.com.springboot.models.Dto.GlossaryDto.G_AppsDto>) dto.getApps().stream()
                    .filter(app -> app.getName() != null && app.getName().toLowerCase().contains(kw))
                    .collect(Collectors.toSet()));
        }

        // Lọc Dashboards
        if (dto.getDashbroards() != null && !dto.getDashbroards().isEmpty()) {
            dto.setDashbroards((Set<bkav.com.springboot.models.Dto.GlossaryDto.G_DashboardDto>) dto.getDashbroards().stream()
                    .filter(db -> db.getName() != null && db.getName().toLowerCase().contains(kw))
                    .collect(Collectors.toSet()));
        }

        // Lọc DataFlows
        if (dto.getDataFactoryDtos() != null && !dto.getDataFactoryDtos().isEmpty()) {
            dto.setDataFactoryDtos((Set<bkav.com.springboot.models.Dto.GlossaryDto.G_DataFactoryDto>) dto.getDataFactoryDtos().stream()
                    .filter(df -> df.getName() != null && df.getName().toLowerCase().contains(kw))
                    .collect(Collectors.toSet()));
        }

        // Lọc DataWarehouses
        if (dto.getDatawarehouses() != null && !dto.getDatawarehouses().isEmpty()) {
            dto.setDatawarehouses((Set<bkav.com.springboot.models.Dto.GlossaryDto.G_DatawarehousesDto>) dto.getDatawarehouses().stream()
                    .filter(dw -> dw.getName() != null && dw.getName().toLowerCase().contains(kw))
                    .collect(Collectors.toSet()));
        }

        if(dto.getDataSourceIntes() != null && !dto.getDataSourceIntes().isEmpty()) {
            dto.setDataSourceIntes(Optional.ofNullable(dto.getDataSourceIntes()).orElse(Collections.emptySet())
                    .stream()
                    .filter(ds -> Optional.ofNullable(ds.getName()).orElse("").toLowerCase().contains(kw))
                    .collect(Collectors.toSet())
            );
        }


        return dto;
    }
    private DomainManageDto filterDomain(DomainManageDto domainManage, String keywordLower) {
        // Apps
        domainManage.setApps(Optional.ofNullable(domainManage.getApps()).orElse(Collections.emptySet())
                .stream()
                .filter(a -> Optional.ofNullable(a.getName()).orElse("").toLowerCase().contains(keywordLower)
                        || Optional.ofNullable(a.getDecscreption()).orElse("").toLowerCase().contains(keywordLower))
                .collect(Collectors.toSet())
        );

        // Dashboards
        domainManage.setDashbroards(Optional.ofNullable(domainManage.getDashbroards()).orElse(Collections.emptySet())
                .stream()
                .filter(d -> Optional.ofNullable(d.getName()).orElse("").toLowerCase().contains(keywordLower)
                        || Optional.ofNullable(d.getDescription()).orElse("").toLowerCase().contains(keywordLower))
                .collect(Collectors.toSet())
        );

        // DataFlows
        domainManage.setDataFactoryDtos(Optional.ofNullable(domainManage.getDataFactoryDtos()).orElse(Collections.emptySet())
                .stream()
                .filter(df -> Optional.ofNullable(df.getName()).orElse("").toLowerCase().contains(keywordLower)
                        || Optional.ofNullable(df.getDescription()).orElse("").toLowerCase().contains(keywordLower))
                .collect(Collectors.toSet())
        );
        domainManage.setDatawarehouses(Optional.ofNullable(domainManage.getDatawarehouses()).orElse(Collections.emptySet())
                .stream()
                .filter(dw -> Optional.ofNullable(dw.getName()).orElse("").toLowerCase().contains(keywordLower)
                        || Optional.ofNullable(dw.getDecscreption()).orElse("").toLowerCase().contains(keywordLower))
                .collect(Collectors.toSet())
        );

        // DataSourceIntes
        domainManage.setDataSourceIntes(Optional.ofNullable(domainManage.getDataSourceIntes()).orElse(Collections.emptySet())
                .stream()
                .filter(ds -> Optional.ofNullable(ds.getName()).orElse("").toLowerCase().contains(keywordLower))
                .collect(Collectors.toSet())
        );
        return  domainManage;

    }

    @Override
    public ResponseEntity<?> mapDomainToRecord(DomainMapRequest request) {
        try {
            AssetType type = AssetType.fromString(request.getType());
            if (type == null) {
                return ResponseEntity.badRequest().body("Invalid type: " + request.getType());
            }

            String sourceId = request.getSourceId();

            // 1) Lấy Glossary và GlossaryManage (tạo nếu chưa có)
            Domain domain = domainRepository.findById(request.getDomainId())
                    .orElseThrow(() -> new IllegalArgumentException("Glossary not found: " + request.getDomainId()));

            DomainManage gm = domain.getDomainManage();
            if (gm == null) {
                gm = new DomainManage();
                gm = domainManageRepository.save(gm);
                domain.setDomainManage(gm);
                // không cần save glossary nếu cascade đúng; để chắc ăn:
                domainRepository.save(domain);
            }

            // 2) Switch theo type để set glossaryManage vào bản ghi tương ứng
            switch (type) {
                case APP: {
                    Apps item = appsRepository.findById(Long.valueOf(sourceId))
                            .orElseThrow(() -> new IllegalArgumentException("App not found: " + sourceId));
                    validateTypeField(item.getType(), AssetType.APP);
//                    if (item.getDomainManage() != null){
//                        return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Đã tồn tại trong Domain"));
//                    }
//
//                    item.setDomainManage(gm);
                    appsRepository.save(item);
                    break;
                }
                case DASHBROARDS: {
                    Dashbroards item = dashbroardsRepository.findById(Long.valueOf(sourceId))
                            .orElseThrow(() -> new IllegalArgumentException("Dashbroards not found: " + sourceId));
                    validateTypeField(item.getType(), AssetType.DASHBROARDS);
//                    if (item.getDomainManage() != null){
//                        return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Đã tồn tại trong Domain"));
//                    }
//
//                    item.setDomainManage(gm);
                    dashbroardsRepository.save(item);
                    break;
                }
                case DATAFLOWS: {
                    DataFactory item = dataFactoryRepository.findByIdAndType(sourceId, "DataFlow")
                            .orElseThrow(() -> new IllegalArgumentException("DataFlows not found: " + sourceId));
                    validateTypeField(item.getType(), AssetType.DATAFLOWS);


                    dataFactoryRepository.save(item);
                    break;
                }
                case DATAPIPELINES: {
                    DataFactory item = dataFactoryRepository.findByIdAndType(sourceId, "Pipeline")
                            .orElseThrow(() -> new IllegalArgumentException("Datapipelines not found: " + sourceId));
                    validateTypeField(item.getType(), AssetType.DATAPIPELINES);


                    dataFactoryRepository.save(item);
                    break;
                }

                case DATAWAREHOUSE: {
                    Datawarehouse item = datawarehouseRepository.findById(Long.valueOf(sourceId))
                            .orElseThrow(() -> new IllegalArgumentException("Datawarehouse not found: " + sourceId));
                    validateTypeField(item.getType(), AssetType.DATAWAREHOUSE);


                    datawarehouseRepository.save(item);
                    break;
                }
                case DATASOURCE: {
                    DataSourceInte item = dataSourceInteRepository.findById(Long.valueOf(sourceId))
                            .orElseThrow(() -> new IllegalArgumentException("DataSource not found: " + sourceId));
                    String current = item.getDataSource_type();
                    if (current == null || !current.equalsIgnoreCase(AssetType.DATASOURCE.getLabel())) {
                        throw new IllegalStateException("Type mismatch: expected DataSource, got: " + current);
                    }

                    dataSourceInteRepository.save(item);
                    break;
                }
                default:
                    throw new IllegalArgumentException("Unsupported type: " + type);
            }
            return ResponseHelper.buildResponse("Thêm tài nguyên thành công ",HttpStatus.OK);
        }  catch (Exception e ){
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50 , "Có lỗi xảy ra "));
        }
    }

    @Override
    public ResponseEntity<?> insertData(DomainInsertDataDto dto, String ip) {
        final String content = "admin insert data";
        try {
            // 1) Validate Workspace existence & get
            Domain domain = domainRepository.findById(dto.getDomainId())
                    .orElseThrow(() -> new IllegalArgumentException("Workspace not found with ID: " + dto.getDomainId()));
            DomainManage dm = domain.getDomainManage();
            if (dm == null) {
                throw new IllegalStateException("Domain is null for workspace ID: " + dto.getDomainId());
            }

            // 2) Parse/validate type
            AssetType type = AssetType.fromString(dto.getType());
            if (type == null) {
                return ResponseHelper.getResponseSearchMess(
                        HttpStatus.OK, new ResponseMess(50, "Invalid type: " + dto.getType())
                );
            }

            int inserted = 0, total = 0;

            // 3) Route by type (batch)
            switch (type) {
                case APP: {
                    Set<Long> ids = parseToLongIds(dto.getSourceIds(), "App");
                    List<Apps> apps = ensureAllFound(appsRepository.findAllById(ids), ids, "App");
                    apps.forEach(a -> validateTypeField(a.getType(), AssetType.APP));

                    List<Long> appIds = apps.stream().map(Apps::getId).collect(Collectors.toList());
                    total = appIds.size();
                    inserted = doBatchInsertLong(SQL_INS_APP, dm.getId(), appIds);
                    break;
                }
                case DASHBROARDS: {
                    Set<Long> ids = parseToLongIds(dto.getSourceIds(), "Dashbroards");
                    List<Dashbroards> dashboards = ensureAllFound(dashbroardsRepository.findAllById(ids), ids, "Dashbroards");
                    dashboards.forEach(db -> validateTypeField(db.getType(), AssetType.DASHBROARDS));

                    List<Long> dashIds = dashboards.stream().map(Dashbroards::getId).collect(Collectors.toList());
                    total = dashIds.size();
                    inserted = doBatchInsertLong(SQL_INS_DASHBOARD, dm.getId(), dashIds);
                    break;
                }
                case DATAWAREHOUSE: {
                    Set<Long> ids = parseToLongIds(dto.getSourceIds(), "Datawarehouse");
                    List<Datawarehouse> dws = ensureAllFound(datawarehouseRepository.findAllById(ids), ids, "Datawarehouse");
                    dws.forEach(dw -> validateTypeField(dw.getType(), AssetType.DATAWAREHOUSE));

                    List<Long> dwIds = dws.stream().map(Datawarehouse::getId).collect(Collectors.toList());
                    total = dwIds.size();
                    inserted = doBatchInsertLong(SQL_INS_DATAWH, dm.getId(), dwIds);
                    break;
                }
                case DATASOURCE: {
                    Set<Long> ids = parseToLongIds(dto.getSourceIds(), "Datafactory");
                    List<DataSourceInte> sources = ensureAllFound(dataSourceInteRepository.findAllById(ids), ids, "DataSource");
                    sources.forEach(dsi -> {
                        String current = dsi.getDataSource_type();
                        if (current == null || !current.equalsIgnoreCase(AssetType.DATASOURCE.getLabel())) {
                            throw new IllegalStateException("Type mismatch: expected DataSource, got: " + current + ", id=" + dsi.getId());
                        }
                    });

                    List<Long> dsiIds = sources.stream().map(DataSourceInte::getId).collect(Collectors.toList());
                    total = dsiIds.size();
                    inserted = doBatchInsertLong(SQL_INS_DATASOURCE, dm.getId(), dsiIds);
                    break;
                }
                case DATAFLOWS: {
                    Set<String> ids = nonEmpty(dto.getSourceIds(), "DataFlow");
                    List<DataFactory> flows = ensureAllFound(
                            dataFactoryRepository.findAllByIdInAndFactoryType(ids, FactoryType.DataFlow),
                            ids, "DataFlow"
                    );
                    flows.forEach(df -> validateFactoryType(df.getFactoryType(), FactoryType.DataFlow));

                    List<String> dfIds = flows.stream().map(DataFactory::getId).collect(Collectors.toList());
                    total = dfIds.size();
                    inserted = doBatchInsertString(SQL_INS_DATAFACTORY, dm.getId(), dfIds);
                    break;
                }
                case DATAPIPELINES: {
                    Set<String> ids = nonEmpty(dto.getSourceIds(), "Pipeline");
                    List<DataFactory> pipes = ensureAllFound(
                            dataFactoryRepository.findAllByIdInAndFactoryType(ids, FactoryType.Pipeline),
                            ids, "Pipeline"
                    );
                    pipes.forEach(pl -> validateFactoryType(pl.getFactoryType(), FactoryType.Pipeline));

                    List<String> plIds = pipes.stream().map(DataFactory::getId).collect(Collectors.toList());
                    total = plIds.size();
                    inserted = doBatchInsertString(SQL_INS_DATAFACTORY, dm.getId(), plIds);
                    break;
                }
                default:
                    throw new IllegalArgumentException("Unsupported type: " + type);
            }

            // Lưu WM nếu cần (không ảnh hưởng đến các bản ghi link)
            domainManageRepository.save(dm);

            int skipped = Math.max(0, total - inserted);
            return ResponseHelper.buildResponse(
                    String.format("Thêm tài nguyên thành công (inserted=%d, skipped=%d)", inserted, skipped),
                    HttpStatus.OK
            );

        } catch (DataIntegrityViolationException | ConstraintViolationException ex) {
            return ResponseHelper.getResponseSearchMess(
                    HttpStatus.OK, new ResponseMess(50, "Dữ liệu đã tồn tại hoặc vi phạm ràng buộc: " + rootCauseMessage(ex))
            );
        } catch (TransactionSystemException | PersistenceException ex) {
            return ResponseHelper.getResponseSearchMess(
                    HttpStatus.OK, new ResponseMess(50, "Lỗi giao dịch: " + rootCauseMessage(ex))
            );
        } catch (Exception e) {
            return ResponseHelper.getResponseSearchMess(
                    HttpStatus.OK, new ResponseMess(50, "Có lỗi xảy ra: " + e.getMessage())
            );
        }
    }

    @Transactional

    public ResponseEntity<?> removeData(DomainRemoveDataDto dto, String ip) {
        try {
            // 1) Validate tag
            if (dto == null || dto.getDomainId() == null) {
                throw new IllegalArgumentException("tagId must not be null");
            }
            Domain domain = domainRepository.findById(dto.getDomainId())
                    .orElseThrow(() -> new IllegalArgumentException("tag not found with ID: " + dto.getDomainId()));
            DomainManage wm = domain.getDomainManage();
            if (wm == null) {
                throw new IllegalStateException("tagManage is null for tag ID: " + dto.getDomainId());
            }

            // 2) Validate & làm sạch referenceId
            Set<String> refIds = cleanRefIds(dto.getReferenceId());
            int requested = refIds.size();
            if (requested == 0) {
                return ResponseHelper.getResponseSearchMess(
                        HttpStatus.OK, new ResponseMess(50, "referenceId must not be empty"));
            }
            List<String> ids = new ArrayList<>(refIds);

            // 3) Xóa Ở TẤT CẢ CÁC BẢNG – id khớp bảng nào xóa bảng đó (có thể xóa ở nhiều bảng)
            int deleted = 0;
            deleted += doBatchDeleteByPk(SQL_DEL_APP_BY_PK, wm.getId(), ids);
            deleted += doBatchDeleteByPk(SQL_DEL_DASHBOARD_BY_PK, wm.getId(), ids);
            deleted += doBatchDeleteByPk(SQL_DEL_DATAWH_BY_PK, wm.getId(), ids);
            deleted += doBatchDeleteByPk(SQL_DEL_DATASOURCE_BY_PK, wm.getId(), ids);
            deleted += doBatchDeleteByPk(SQL_DEL_DATAFACT_BY_PK, wm.getId(), ids);

            // 4) Trả kết quả
            String msg = String.format(
                    "Xóa theo referenceId hoàn tất: requested=%d, deleted_rows=%d",
                    requested, deleted
            );
            return ResponseHelper.buildResponse(msg, HttpStatus.OK);

        } catch (Exception e) {
            return ResponseHelper.getResponseSearchMess(
                    HttpStatus.OK,
                    new ResponseMess(50, "Có lỗi xảy ra khi xóa: " + rootCauseMessage(e))
            );
        }
    }

    private Set<String> cleanRefIds(Set<String> ids) {
        if (ids == null) return Collections.emptySet();
        return ids.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
    /** Batch delete theo PK(id) + workspace_manage_id */
    private int doBatchDeleteByPk(String sql, Long wmId, List<String> refIds) {
        if (refIds == null || refIds.isEmpty()) return 0;

        int[][] results = jdbcTemplate.batchUpdate(
                sql,
                refIds,
                refIds.size(),
                (ps, id) -> {
                    ps.setLong(1, wmId);
                    ps.setString(2, id);
                }
        );
        return countAffected(results);
    }

    private int doBatchDeleteLong(String sql, Long wmId, List<Long> childIds) {
        if (childIds == null || childIds.isEmpty()) return 0;

        int[][] results = jdbcTemplate.batchUpdate(
                sql,
                childIds,
                childIds.size(),
                (ps, id) -> {
                    ps.setLong(1, wmId);
                    ps.setLong(2, id);
                }
        );

        return countAffected(results);
    }

    private int doBatchDeleteString(String sql, Long wmId, List<String> childIds) {
        if (childIds == null || childIds.isEmpty()) return 0;

        int[][] results = jdbcTemplate.batchUpdate(
                sql,
                childIds,
                childIds.size(),
                (ps, id) -> {
                    ps.setLong(1, wmId);
                    ps.setString(2, id);
                }
        );

        return countAffected(results);
    }

    /** Tổng số row bị ảnh hưởng cho kết quả 2 chiều (nhiều batch). */
    private int countAffected(int[][] allBatches) {
        if (allBatches == null) return 0;
        int total = 0;
        for (int[] batch : allBatches) {
            total += countAffected(batch);
        }
        return total;
    }

    /** Tổng số row bị ảnh hưởng cho 1 batch:
     *  >0: cộng đúng số row
     *  SUCCESS_NO_INFO (-2): cộng 1 (bảo thủ)
     *  EXECUTE_FAILED (-3): bỏ qua
     */
    private int countAffected(int[] counts) {
        if (counts == null) return 0;
        int total = 0;
        for (int c : counts) {
            if (c > 0) total += c;
            else if (c == Statement.SUCCESS_NO_INFO) total += 1;
            // EXECUTE_FAILED (-3) -> bỏ qua hoặc log nếu cần
        }
        return total;
    }



//    private DomainManage filterGlossary(DomainManage domainManage, String keywordLower) {
//        // Apps
//        domainManage.setApps(Optional.ofNullable(domainManage.getApps()).orElse(Collections.emptyList())
//                .stream()
//                .filter(a -> Optional.ofNullable(a.getName()).orElse("").toLowerCase().contains(keywordLower)
//                        || Optional.ofNullable(a.getDecscreption()).orElse("").toLowerCase().contains(keywordLower))
//                .collect(Collectors.toList())
//        );
//
//        // Dashboards
//        domainManage.setDashbroards(Optional.ofNullable(domainManage.getDashbroards()).orElse(Collections.emptyList())
//                .stream()
//                .filter(d -> Optional.ofNullable(d.getName()).orElse("").toLowerCase().contains(keywordLower)
//                        || Optional.ofNullable(d.getDescription()).orElse("").toLowerCase().contains(keywordLower)
//                        || Optional.ofNullable(d.getStatus()).orElse("").toLowerCase().contains(keywordLower))
//                .collect(Collectors.toList())
//        );
//
//        // DataFactory
//        domainManage.setDataFactories(Optional.ofNullable(domainManage.getDataFactories()).orElse(Collections.emptyList())
//                .stream()
//                .filter(df -> Optional.ofNullable(df.getName()).orElse("").toLowerCase().contains(keywordLower)
//                        || Optional.ofNullable(df.getDescription()).orElse("").toLowerCase().contains(keywordLower))
//                .collect(Collectors.toList())
//        );
//
//
//        // Datawarehouses
//        domainManage.setDatawarehouses(Optional.ofNullable(domainManage.getDatawarehouses()).orElse(Collections.emptyList())
//                .stream()
//                .filter(dw -> Optional.ofNullable(dw.getName()).orElse("").toLowerCase().contains(keywordLower)
//                        || Optional.ofNullable(dw.getDecscreption()).orElse("").toLowerCase().contains(keywordLower))
//                .collect(Collectors.toList())
//        );
//
//        // DataSourceIntes
//        domainManage.setDataSourceIntes(Optional.ofNullable(domainManage.getDataSourceIntes()).orElse(Collections.emptyList())
//                .stream()
//                .filter(ds -> Optional.ofNullable(ds.getName()).orElse("").toLowerCase().contains(keywordLower))
//                .collect(Collectors.toList())
//        );
//        return  domainManage;
//
//    }


//    private DomeinResponseDTO mapToDomeinResponseDTO(Domain g) {
//        DomeinResponseDTO dto = new DomeinResponseDTO();
//        dto.setId(g.getId());
//        dto.setName(g.getName());
//        dto.setCreatedDate(g.getCreatedDate());
//        dto.setModifiedDate(g.getModifiedDate());
//        dto.setDescription(g.getDescription());
//        if (g.getDomainManage() != null) {
//            DomainManage gm = g.getDomainManage();
//            DomainManageDto m = new DomainManageDto();
//            m.setId(gm.getId());
//            m.setDomainId(g.getId() != null ? g.getId().toString() : null);
//
//            // apps
//            m.setApps(Optional.ofNullable(gm.getApps())
//                    .orElseGet(Collections::emptyList) // Set -> stream ok
//                    .stream()
//                    .map(this::toAppsDto)
//                    .collect(java.util.stream.Collectors.toList())
//            );
//
//            // dashbroards
//            m.setDashbroards(Optional.ofNullable(gm.getDashbroards())
//                    .orElseGet(java.util.Collections::emptyList)
//                    .stream()
//                    .map(this::toDashbroardsDto)
//                    .collect(java.util.stream.Collectors.toList())
//            );
////
////        // dataFactory
//            m.setDataFactories(Optional.ofNullable(gm.getDataFactories())
//                    .orElseGet(java.util.Collections::emptyList)
//                    .stream()
//                    .map(this::toDataFactoryDto)
//                    .collect(java.util.stream.Collectors.toList())
//            );
//
////
////        // datawarehouses
//            m.setDatawarehouses(Optional.ofNullable(gm.getDatawarehouses())
//                    .orElseGet(java.util.Collections::emptyList)
//                    .stream()
//                    .map(this::toDatawarehouseDto)
//                    .collect(java.util.stream.Collectors.toList())
//            );
//
//            dto.setDomainManage(m);
//        }
//        return dto;
//    }


    private AppsDto toAppsDto(Apps a) {
        AppsDto d = new AppsDto();
        d.setId(a.getId());
        d.setName(a.getName());
        d.setDecscreption(a.getDecscreption());
        d.setDateCreated(a.getDateCreated());
        d.setDateModified(a.getDateModified());
        // Nếu bạn có tagManageId, workspace... trong DTO thì map thêm tại đây
        return d;
    }
    //
    private G_DashboardDto toDashbroardsDto(Dashbroards x) {
        G_DashboardDto d = new G_DashboardDto();
        d.setId(x.getId());
        d.setName(x.getName());
        d.setStatus(x.getStatus());
        d.setTags(x.getTags());
        d.setDashboardPageId(x.getDashboardPageId());
        // entity thường là createDate/updateDate -> map sang DTO: dateCreate/dateMotified
        d.setDepartmentId(x.getDepartmentId());
        d.setDescription(x.getDescription());
        d.setHasfrientUrl(x.getHasfrientUrl());
        d.setInfographic(x.getInfographic());
        return d;
    }
    //
    private G_DataFactoryDto toDataFactoryDto(DataFactory d) {
        if (d == null) {
            return null;
        }

        return G_DataFactoryDto.builder()
                .id(d.getId())
                .name(d.getName())
                .description(d.getDescription())
                .idAlias(d.getIdAlias())
                .factoryStatus(d.getFactoryStatus())
                .factoryType(d.getFactoryType())
                .queued(d.getQueued())
                .read(d.getRead())
                .write(d.getWrite())
                .createTime(d.getCreateTime())
                .modifyTime(d.getModifyTime())
                .createBy(d.getCreateBy())
                .updateBy(d.getUpdateBy())
                .build();
    }

    //
    private G_DatawarehousesDto toDatawarehouseDto(Datawarehouse w) {
        G_DatawarehousesDto d = new G_DatawarehousesDto();
        d.setId(w.getId());
        d.setName(w.getName());
        d.setDecscreption(w.getDecscreption());
        d.setDateCreated(w.getDateCreated());
        d.setDateModified(w.getDateModified());
        return d;
    }

    /* === Batch helpers === */
    private int doBatchInsertLong(String sql, Long wmId, List<Long> childIds) {
        if (childIds == null || childIds.isEmpty()) return 0;
        int[][] r = jdbcTemplate.batchUpdate(sql, childIds, childIds.size(), (ps, id) -> {
            ps.setLong(1, wmId);
            ps.setLong(2, id);
        });
        // MySQL: INSERT IGNORE → duplicate trả 0, insert trả 1
        return 1;
    }

    private int doBatchInsertString(String sql, Long wmId, List<String> childIds) {
        if (childIds == null || childIds.isEmpty()) return 0;
        int[][] r = jdbcTemplate.batchUpdate(sql, childIds, childIds.size(), (ps, id) -> {
            ps.setLong(1, wmId);
            ps.setString(2, id);
        });
        return 1;
    }

    private String rootCauseMessage(Throwable t) {
        Throwable cur = t;
        while (cur.getCause() != null) cur = cur.getCause();
        return cur.getMessage();
    }

    /* ===================== Helpers ===================== */
    private void validateFactoryType(FactoryType current, FactoryType expected) {
        if (current == null || current != expected) {
            throw new IllegalStateException("Type mismatch: expected " + expected + ", got: " + current);
        }
    }

    private void validateTypeField(String currentType, AssetType expected) {
        if (currentType == null) {
            throw new IllegalStateException("Type field is null; expected: " + expected.getLabel());
        }
        if (!currentType.equalsIgnoreCase(expected.getLabel()) &&
                !currentType.equalsIgnoreCase(expected.name())) { // accept enum name or label
            throw new IllegalStateException("Type mismatch: expected " + expected + ", got: " + currentType);
        }
    }

    private Set<Long> parseToLongIds(Set<String> rawIds, String label) {
        Set<String> ids = nonEmpty(rawIds, label);
        try {
            return ids.stream().map(Long::parseLong).collect(Collectors.toCollection(LinkedHashSet::new));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(label + " IDs must be numeric.");
        }
    }

    private <T> List<T> ensureAllFound(List<T> found, Collection<?> requestedIds, String label) {
        if (found == null || found.isEmpty()) {
            throw new NoSuchElementException(label + " not found: " + requestedIds);
        }
        if (found.size() != requestedIds.size()) {
            // figure out which are missing (works if T has getId; otherwise rely on size mismatch)
            Set<Object> requested = new HashSet<>(requestedIds);
            Set<Object> actual = found.stream().map(this::extractIdIfPossible).collect(Collectors.toSet());
            requested.removeAll(actual);
            if (!requested.isEmpty()) {
                throw new NoSuchElementException(label + " not found: " + requested);
            }
        }
        return found;
    }

    private Object extractIdIfPossible(Object entity) {
        try { // try common getId pattern via reflection (keeps helpers generic)
            return entity.getClass().getMethod("getId").invoke(entity);
        } catch (Exception ignored) {
            return entity; // fall back — size-based validation already done
        }
    }

    private Set<String> nonEmpty(Set<String> rawIds, String label) {
        if (rawIds == null || rawIds.isEmpty()) {
            throw new IllegalArgumentException(label + " IDs are empty");
        }
        return rawIds;
    }


}