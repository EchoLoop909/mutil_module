package bkav.com.springboot.services.impl;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.config.EnableTenantFilter;
import bkav.com.springboot.mapper.WorkspaceMapper;
import bkav.com.springboot.models.Dto.*;
import bkav.com.springboot.models.Dto.DataSourceDto.DataSourceGetDto;
import bkav.com.springboot.models.Dto.GlossaryDto.G_AppsDto;
import bkav.com.springboot.models.Dto.Tag.TagInsertDataDto;
import bkav.com.springboot.models.Dto.Tag.TagInsertDto;
import bkav.com.springboot.models.Dto.Tag.TagRemoveDataDto;
import bkav.com.springboot.models.Entities.*;
import bkav.com.springboot.models.Entities.DataSource.DataSourceInte;
import bkav.com.springboot.models.Enum.AssetType;
import bkav.com.springboot.models.Enum.FactoryType;
import bkav.com.springboot.models.mapper.TagManageMapper;
import bkav.com.springboot.models.mapper.TagMapper;
import bkav.com.springboot.payload.response.MessageResponse;
import bkav.com.springboot.payload.util.Message;
import bkav.com.springboot.payload.util.Status;
import bkav.com.springboot.repository.*;
import bkav.com.springboot.repository.DataSource.DataSourceInteRepository;
import bkav.com.springboot.repository.Tag.*;
import bkav.com.springboot.services.TagService;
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
import java.util.function.Function;
import java.util.stream.Collectors;


@Service
public class TagServiceImpl implements TagService {

    @Autowired
    private DataSourceInteRepository dataSourceInteRepository;

    @Autowired
    private DatawarehouseRepository datawarehouseRepository;

    @Autowired
    private DashbroardsRepository dashbroardsRepository;

    @Autowired
    private AppsRepository appsRepository;

    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private ActivityLogRepository activityLogRepository;

    @Autowired
    private TenantRepository tenantRepository;

    private static final Logger logger = LoggerFactory.getLogger(TagServiceImpl.class);

    @Autowired
    private ExplorerRepository explorerRepository;

    @Autowired
    private TagManageRepository tagManageRepository;

    @Autowired
    private TagManageMapper tagManageMapper;

    @Autowired
    private DataFactoryRepository dataFactoryRepository;

    @Autowired
    private TagManageAppRepository tagManageAppRepository;

    @Autowired
    private TagManageDashboardRepository tagManageDashboardRepository;

    @Autowired
    private TagManageDataFactoryRepository tagManageDataFactoryRepository;

    @Autowired
    private TagManageDataSourceInteRepository tagManageDataSourceInteRepository;

    @Autowired
    private TagManageDatawarehouseRepository tagManageDatawarehouseRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final String SQL_INS_APP         = "INSERT IGNORE INTO gvn_tag_manage_app (tag_manage_id, app_id) VALUES (?, ?)";
    private static final String SQL_INS_DASHBOARD   = "INSERT IGNORE INTO gvn_tag_manage_dashboard (tag_manage_id, dashboard_id) VALUES (?, ?)";
    private static final String SQL_INS_DATAWH      = "INSERT IGNORE INTO gvn_tag_manage_datawarehouse (tag_manage_id, datawarehouse_id) VALUES (?, ?)";
    private static final String SQL_INS_DATASOURCE  = "INSERT IGNORE INTO gvn_tag_manage_datasourceinte (tag_manage_id, datasourceinte_id) VALUES (?, ?)";
    private static final String SQL_INS_DATAFACTORY = "INSERT IGNORE INTO gvn_tag_manage_datafactory (tag_manage_id, datafactory_id) VALUES (?, ?)";

    // delete resource

    /* ===== DELETE SQLs by PK(id) =====
       Mỗi bảng liên kết đều có cột: id (CHAR(36) PK) + tag_manage_id (BIGINT) */
    private static final String SQL_DEL_APP_BY_PK =
            "DELETE FROM gvn_tag_manage_app WHERE tag_manage_id=? AND id=?";
    private static final String SQL_DEL_DASHBOARD_BY_PK =
            "DELETE FROM gvn_tag_manage_dashboard WHERE tag_manage_id=? AND id=?";
    private static final String SQL_DEL_DATAWH_BY_PK =
            "DELETE FROM gvn_tag_manage_datawarehouse WHERE tag_manage_id=? AND id=?";
    private static final String SQL_DEL_DATASOURCE_BY_PK =
            "DELETE FROM gvn_tag_manage_datasource_inte WHERE tag_manage_id=? AND id=?";
    private static final String SQL_DEL_DATAFACT_BY_PK =
            "DELETE FROM gvn_tag_manage_datafactory WHERE tag_manage_id=? AND id=?";

    @Autowired
    private DomainRepository domainRepository;

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<?> getlist(Long id, String name, String ip, int pageIdx, int pageSize) {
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
            Page<Tag> page = tagRepository.page(id, safeName, tenantId, paging);

            // Khi mapper truy cập các collection LAZY, Hibernate sẽ batch theo default_batch_fetch_size
            List<TagDto> results = page.getContent().stream()
                    .map(TagMapper::toDto)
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
    @Override
    public ResponseEntity<?> insert(TagInsertDto dto, String ip) {
        int type = 1;
        String content = "admin insert license";
        try {
            logger.info("Insert method License start !");
            if (tagRepository.existsByName(dto.getName())) {
                return ResponseEntity.badRequest().body(new MessageResponse(Status.FAIL, "Tên đã tồn tại!", false, true));
            }

//            if(dto.getWorkspaceManageInsertDto() == null){
//                return ResponseEntity.badRequest().body(new MessageResponse(Status.FAIL, "Workspace not found", false, true));
//            }

            Tenant tenant = new Tenant();
            tenant = tenantRepository.findById(TenantContextHolder.getTenantId())
                    .orElseThrow(() -> new RuntimeException("Tenant not found with ID: " + TenantContextHolder.getTenantId()));

            TagManage tagManage = new TagManage();
            tagManage.setTenant(tenant);
            tagManage = tagManageRepository.save(tagManage);

            Tag tag = new Tag();
            tag.setName(dto.getName());
            tag.setDescription(dto.getDescription());
            tag.setIsActive(true);
            tag.setDateCreated(new Date());
            tag.setDateModified(new Date());
            tag.setTagManage(tagManage);
            tag.setTenant(tenant);

            Tag savedTag = tagRepository.save(tag);

            // Gán ngược lại quan hệ 1-1
            tagManage.setTag(savedTag);
            tagManageRepository.save(tagManage);

            logger.info("Apps inserted successfully: {}",tag.getName());
            ActivityLog activityLogSave = new ActivityLog(type,ip, 67L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "INSERT SUCCESSFULLY"));
        } catch (Exception e) {
            logger.error("error" + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0,ip, 67L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error excepted"));
        }
    }

    @Override
    public ResponseEntity<?> update(TagUpdateDto dto, String ip) {
        String content = "admin apps update";
        int type = 1;
        try {
            logger.info("Update method apps start !");
            Tag tag = tagRepository.findById(dto.getId()).orElseThrow(() -> new RuntimeException("workspace not found"));
            if (tagRepository.existsByNameAndIdNot(dto.getName(),dto.getId())) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(new MessageResponse(Status.FAIL, "Tên đã tồn tại!", false, true));
            }

            tag.setName(dto.getName());
            tag.setDescription(dto.getDescription());
            tag.setDateModified(new Date());
            tag.setDateCreated(new Date());
            tagRepository.save(tag);
            logger.info("insert success activity log");
            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "PUT");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "UPDATE SUCCESSFULLY"));
        }catch (RuntimeException e) {
            logger.error("Error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "DELETE");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.FOUND, new ResponseMess(1, e.getMessage()));
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0,ip, 67L, "admin", content, new Date(), "PUT");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50,"Error exception"));
        }
    }

    @Override
    public ResponseEntity<?> getSearch(Long id, String keyword, String ip, int page, int pageSize) {
        String content = "admin get list workspace manage";
        try {
            String keywordLower = Optional.ofNullable(keyword).orElse("").toLowerCase();

            if (id != null) {
                // Lọc theo ID
                Optional<Tag> tagManageOpt = tagRepository.findById(id);
                if (!tagManageOpt.isPresent()) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ResponseMess(404, "WorkspaceManage not found"));
                }

                TagDto tag = TagMapper.toDto(tagManageOpt.get()) ;

                TagManageDto tagManage = filterTag(tag.getTagManageDto(), keywordLower);
                tag.setTagManageDto(tagManage);
                return ResponseHelper.buildResponse(tag,HttpStatus.OK);
            } else {
                // Không có ID -> trả về danh sách phân trang
                Page<TagManage> pageResult = tagManageRepository.findAll(
                        PageRequest.of(page, pageSize)
                );

                List<TagManageDto> results = pageResult.getContent().stream()
                        .map(TagMapper::toManageDto)
                        .map(dto -> filterTagManageDto(dto, keywordLower))
                        .collect(Collectors.toList());

                return ResponseHelper.getResponses(results, pageResult.getTotalElements(),
                        pageResult.getTotalPages(), HttpStatus.OK);
            }
        } catch (Exception e) {
            logger.error("Error in getlist: {}", e.getMessage(), e);
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "DELETE");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.EXPECTATION_FAILED, new ResponseMess(50, "Error occurred"));
        }
    }



    private TagManageDto filterTagManageDto(TagManageDto dto, String keyword) {
        if (dto == null || keyword == null || keyword.isEmpty()) {
            return dto;
        }

        String kw = keyword.toLowerCase();

        // Lọc Apps
        if (dto.getApps() != null && !dto.getApps().isEmpty()) {
            dto.setApps((Set<G_AppsDto>) dto.getApps().stream()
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

    private TagManageDto filterTag(TagManageDto tagManage, String keywordLower) {
        // Apps
        tagManage.setApps( Optional.ofNullable(tagManage.getApps()).orElse(Collections.emptySet())
                .stream()
                .filter(a -> Optional.ofNullable(a.getName()).orElse("").toLowerCase().contains(keywordLower)
                        || Optional.ofNullable(a.getDecscreption()).orElse("").toLowerCase().contains(keywordLower))
                .collect(Collectors.toSet())
        );

        // Dashboards
        tagManage.setDashbroards(Optional.ofNullable(tagManage.getDashbroards()).orElse(Collections.emptySet())
                .stream()
                .filter(d -> Optional.ofNullable(d.getName()).orElse("").toLowerCase().contains(keywordLower)
                        || Optional.ofNullable(d.getDescription()).orElse("").toLowerCase().contains(keywordLower))
                .collect(Collectors.toSet())
        );

        // DataFlows
        tagManage.setDataFactoryDtos(Optional.ofNullable(tagManage.getDataFactoryDtos()).orElse(Collections.emptySet())
                .stream()
                .filter(df -> Optional.ofNullable(df.getName()).orElse("").toLowerCase().contains(keywordLower)
                        || Optional.ofNullable(df.getDescription()).orElse("").toLowerCase().contains(keywordLower))
                .collect(Collectors.toSet())
        );


        // Datawarehouses
        tagManage.setDatawarehouses(Optional.ofNullable(tagManage.getDatawarehouses()).orElse(Collections.emptySet())
                .stream()
                .filter(dw -> Optional.ofNullable(dw.getName()).orElse("").toLowerCase().contains(keywordLower)
                        || Optional.ofNullable(dw.getDecscreption()).orElse("").toLowerCase().contains(keywordLower))
                .collect(Collectors.toSet())
        );

        // DataSourceIntes
        tagManage.setDataSourceIntes(Optional.ofNullable(tagManage.getDataSourceIntes()).orElse(Collections.emptySet())
                .stream()
                .filter(ds -> Optional.ofNullable(ds.getName()).orElse("").toLowerCase().contains(keywordLower))
                .collect(Collectors.toSet())
        );
        return  tagManage;

    }

    @Override
    @Transactional
    public ResponseEntity<?> delete(DeleteDto deleteDto, String ip) {
        String content = "admin department delete";
        int type = 1;
        try {
            Optional<Tag> tagOpt = tagRepository.findById(Long.valueOf(deleteDto.getId()));
            if (!tagOpt.isPresent()) {
                logger.info("department not exits id: " + deleteDto.getId());
                activityLogRepository.save(new ActivityLog(type, ip, 67L, "admin", content, new Date(), "DELETE"));
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK,
                        new ResponseMess(50, "DepartmentId not exists"));
            }

            Tag tag = tagOpt.get();
            TagManage wm = tag.getTagManage();

            if (wm != null) {
//                 set null quan hệ để không cascade delete
                if (wm.getAppLinks() != null) {
                    wm.getAppLinks().forEach(app -> app.setTagManage(null));
                }
                if (wm.getDashboardLinks() != null) {
                    wm.getDashboardLinks().forEach(d -> d.setTagManage(null));
                }
                if (wm.getDataFactoryLinks() != null) {
                    wm.getDataFactoryLinks().forEach(df -> df.setTagManage(null));
                }
                if (wm.getDatawarehouseLinks() != null) {
                    wm.getDatawarehouseLinks().forEach(dw -> dw.setTagManage(null));
                }
                if (wm.getDataSourceLinks() != null) {
                    wm.getDataSourceLinks().forEach(ds -> ds.setTagManage(null));
                }

                tagManageRepository.save(wm);
                tag.setTagManage(null);

            }
            // xóa domain
            tagRepository.delete(tag);
            if (wm != null) {
                tagManageRepository.delete(wm);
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
    @Transactional
    public ResponseEntity<?> insertData(TagInsertDataDto dto, String ip) {
        final String content = "admin insert data";
        try {
            Tag tag = tagRepository.findById(dto.getTagId())
                    .orElseThrow(() -> new IllegalArgumentException("tag not found with ID: " + dto.getTagId()));
            TagManage wm = tag.getTagManage();
            if (wm == null) {
                throw new IllegalStateException("tagManage is null for workspace ID: " + dto.getTagId());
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
                    Set<Long> ids = parseToLongIds(dto.getSourceId(), "App");
                    List<Apps> apps = ensureAllFound(appsRepository.findAllById(ids), ids, "App");
                    apps.forEach(a -> validateTypeField(a.getType(), AssetType.APP));

                    List<Long> appIds = apps.stream().map(Apps::getId).collect(Collectors.toList());
                    total = appIds.size();
                    inserted = doBatchInsertLong(SQL_INS_APP, wm.getId(), appIds);
                    break;
                }
                case DASHBROARDS: {
                    Set<Long> ids = parseToLongIds(dto.getSourceId(), "Dashbroards");
                    List<Dashbroards> dashboards = ensureAllFound(dashbroardsRepository.findAllById(ids), ids, "Dashbroards");
                    dashboards.forEach(db -> validateTypeField(db.getType(), AssetType.DASHBROARDS));

                    List<Long> dashIds = dashboards.stream().map(Dashbroards::getId).collect(Collectors.toList());
                    total = dashIds.size();
                    inserted = doBatchInsertLong(SQL_INS_DASHBOARD, wm.getId(), dashIds);
                    break;
                }
                case DATAWAREHOUSE: {
                    Set<Long> ids = parseToLongIds(dto.getSourceId(), "Datawarehouse");
                    List<Datawarehouse> dws = ensureAllFound(datawarehouseRepository.findAllById(ids), ids, "Datawarehouse");
                    dws.forEach(dw -> validateTypeField(dw.getType(), AssetType.DATAWAREHOUSE));

                    List<Long> dwIds = dws.stream().map(Datawarehouse::getId).collect(Collectors.toList());
                    total = dwIds.size();
                    inserted = doBatchInsertLong(SQL_INS_DATAWH, wm.getId(), dwIds);
                    break;
                }
                case DATASOURCE: {
                    Set<Long> ids = parseToLongIds(dto.getSourceId(), "DataSource");
                    List<DataSourceInte> sources = ensureAllFound(dataSourceInteRepository.findAllById(ids), ids, "DataSource");
                    sources.forEach(dsi -> {
                        String current = dsi.getDataSource_type();
                        if (current == null || !current.equalsIgnoreCase(AssetType.DATASOURCE.getLabel())) {
                            throw new IllegalStateException("Type mismatch: expected DataSource, got: " + current + ", id=" + dsi.getId());
                        }
                    });

                    List<Long> dsiIds = sources.stream().map(DataSourceInte::getId).collect(Collectors.toList());
                    total = dsiIds.size();
                    inserted = doBatchInsertLong(SQL_INS_DATASOURCE, wm.getId(), dsiIds);
                    break;
                }
                case DATAFLOWS: {
                    Set<String> ids = nonEmpty(dto.getSourceId(), "DataFlow");
                    List<DataFactory> flows = ensureAllFound(
                            dataFactoryRepository.findAllByIdInAndFactoryType(ids, FactoryType.DataFlow),
                            ids, "DataFlow"
                    );
                    flows.forEach(df -> validateFactoryType(df.getFactoryType(), FactoryType.DataFlow));

                    List<String> dfIds = flows.stream().map(DataFactory::getId).collect(Collectors.toList());
                    total = dfIds.size();
                    inserted = doBatchInsertString(SQL_INS_DATAFACTORY, wm.getId(), dfIds);
                    break;
                }
                case DATAPIPELINES: {
                    Set<String> ids = nonEmpty(dto.getSourceId(), "Pipeline");
                    List<DataFactory> pipes = ensureAllFound(
                            dataFactoryRepository.findAllByIdInAndFactoryType(ids, FactoryType.Pipeline),
                            ids, "Pipeline"
                    );
                    pipes.forEach(pl -> validateFactoryType(pl.getFactoryType(), FactoryType.Pipeline));

                    List<String> plIds = pipes.stream().map(DataFactory::getId).collect(Collectors.toList());
                    total = plIds.size();
                    inserted = doBatchInsertString(SQL_INS_DATAFACTORY, wm.getId(), plIds);
                    break;
                }
                default:
                    throw new IllegalArgumentException("Unsupported type: " + type);
            }

            // Lưu WM nếu cần (không ảnh hưởng đến các bản ghi link)
            tagManageRepository.save(wm);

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


    // remove resource data

    @Transactional

    public ResponseEntity<?> removeData(TagRemoveDataDto dto, String ip) {
        try {
            // 1) Validate tag
            if (dto == null || dto.getTagId() == null) {
                throw new IllegalArgumentException("tagId must not be null");
            }
            Tag tag = tagRepository.findById(dto.getTagId())
                    .orElseThrow(() -> new IllegalArgumentException("tag not found with ID: " + dto.getTagId()));
            TagManage wm = tag.getTagManage();
            if (wm == null) {
                throw new IllegalStateException("tagManage is null for tag ID: " + dto.getTagId());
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

    /* ===================== Batch helpers ===================== */

    private Set<String> cleanRefIds(Set<String> ids) {
        if (ids == null) return Collections.emptySet();
        return ids.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toCollection(LinkedHashSet::new));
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





}

