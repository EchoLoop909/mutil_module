package bkav.com.springboot.services.impl;

import bkav.com.springboot.ResHelper.CustomResponseException;
import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.config.EnableTenantFilter;
import bkav.com.springboot.models.Dto.*;
import bkav.com.springboot.models.Dto.DataSourceDto.DataSourceInteGetlistDto;
import bkav.com.springboot.models.Dto.GlossaryDto.*;
import bkav.com.springboot.models.Dto.GlossaryDto.G_AppsDto;
import bkav.com.springboot.models.Entities.*;
import bkav.com.springboot.models.Entities.DataSource.DataSourceInte;
import bkav.com.springboot.models.Entities.FK.Governance.*;
import bkav.com.springboot.models.Enum.AssetType;
import bkav.com.springboot.models.Enum.FactoryType;
import bkav.com.springboot.models.mapper.GlossaryMapper;
import bkav.com.springboot.payload.response.MessageResponse;
import bkav.com.springboot.payload.util.Message;
import bkav.com.springboot.payload.util.Status;
import bkav.com.springboot.repository.*;
import bkav.com.springboot.repository.DataSource.DataSourceInteRepository;
import bkav.com.springboot.services.GlossaryService;
import bkav.com.springboot.tenant.TenantContextHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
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
public class GlossaryServiceImpl implements GlossaryService {

    @Autowired
    private DataDactoryRepository dataDactoryRepository;

    @Autowired
    private DataSourceInteRepository dataSourceInteRepository;
    @Autowired
    private DatawarehouseRepository datawarehouseRepository;
    @Autowired
    private DashbroardsRepository dashbroardsRepository;
    @Autowired
    private AppsRepository appsRepository;

    @Autowired
    private GlossaryRepository glossaryRepository;

    @Autowired
    private ActivityLogRepository activityLogRepository;

    @Autowired
    private TenantRepository tenantRepository;

    @Autowired
    private GlossaryMapper glossaryMapper;

    private static final Logger logger = LoggerFactory.getLogger(GlossaryServiceImpl.class);
    @Autowired
    private GlossaryManageRepository glossaryManageRepository;
    @Autowired
    private DataFactoryRepository dataFactoryRepository;


    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final String SQL_INS_APP         = "INSERT IGNORE INTO gvn_glossary_manage_app (glossary_manage_id, app_id) VALUES (?, ?)";
    private static final String SQL_INS_DASHBOARD   = "INSERT IGNORE INTO gvn_glossary_manage_dashboard (glossary_manage_id, dashboard_id) VALUES (?, ?)";
    private static final String SQL_INS_DATAWH      = "INSERT IGNORE INTO gvn_glossary_manage_datawarehouse (glossary_manage_id, datawarehouse_id) VALUES (?, ?)";
    private static final String SQL_INS_DATASOURCE  = "INSERT IGNORE INTO gvn_glossary_manage_datasourceinte (glossary_manage_id, datasourceinte_id) VALUES (?, ?)";
    private static final String SQL_INS_DATAFACTORY = "INSERT IGNORE INTO gvn_glossary_manage_datafactory (glossary_manage_id, datafactory_id) VALUES (?, ?)";



    /* ===== DELETE SQLs by PK(id) =====
   Mỗi bảng liên kết đều có cột: id (CHAR(36) PK) + workspace_manage_id (BIGINT) */
    private static final String SQL_DEL_APP_BY_PK =
            "DELETE FROM gvn_glossary_manage_app WHERE glossary_manage_id=? AND id=?";
    private static final String SQL_DEL_DASHBOARD_BY_PK =
            "DELETE FROM gvn_glossary_manage_dashboard WHERE glossary_manage_id=? AND id=?";
    private static final String SQL_DEL_DATAWH_BY_PK =
            "DELETE FROM gvn_glossary_manage_datawarehouse WHERE glossary_manage_id=? AND id=?";
    private static final String SQL_DEL_DATASOURCE_BY_PK =
            "DELETE FROM gvn_glossary_manage_datasourceinte WHERE glossary_manage_id=? AND id=?";
    private static final String SQL_DEL_DATAFACT_BY_PK =
            "DELETE FROM gvn_glossary_manage_datafactory WHERE glossary_manage_id=? AND id=?";

    @Override
    @EnableTenantFilter
    public ResponseEntity<?> getList(String name, String ip) {
        final int type = 1;
        final String content = "admin get list glossary start";

        try {
            String searchName = (name == null || name.trim().isEmpty()) ? null : name.trim();

            List<Glossary> glossaryPage;

            if (searchName == null) {
                logger.info("All glossary (no name filter), tenantId={}", TenantContextHolder.getTenantId());
                activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET"));
                glossaryPage = glossaryRepository.findAll();
            } else {
                String q =  searchName.toLowerCase();
                logger.info("Search glossary by name='{}', tenantId={}", q, TenantContextHolder.getTenantId());
                glossaryPage = glossaryRepository.findGlossary(q, TenantContextHolder.getTenantId());
            }

            // Map sang DTO
            List<GlossaryResponseDTO> dtoList = glossaryPage
                    .stream()
                    .map(this::mapToGlossaryResponseDTO)
                    .collect(Collectors.toList());

            activityLogRepository.save(new ActivityLog(type, ip, 67L, "admin", content, new Date(), "GET"));

            return ResponseHelper.buildResponse(
                    dtoList,
//                    glossaryPage.getTotalElements(),
//                    glossaryPage.getTotalPages(),
                    HttpStatus.OK
            );

        } catch (Exception e) {
            logger.error("error: ", e);
            activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET"));
            return ResponseEntity.badRequest()
                    .body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }


    @Override
    public ResponseEntity<?> insert(GlossaryCreateDTO dto, String ip) {
        int type = 1;
        String content = "admin insert tag start";
        try {

            if(dto.getName() == null || dto.getName().trim().isEmpty()) {
                return ResponseHelper.getResponseSearchMess(
                        HttpStatus.BAD_REQUEST,
                        new ResponseMess(50, "Tên không hợp lệ")
                );
            }

            Tenant tenant = tenantRepository.findById(TenantContextHolder.getTenantId())
                    .orElseThrow(() -> new RuntimeException("Tenant not found"));

            Glossary glossary = glossaryMapper.toEntity(dto);
            glossary.setTenant(tenant);
            glossary.setCreateDate(new Date());
            glossary.setUpdateDate(new Date());
            glossary.setLevel(1);

            Long parentId = dto.getParentId();

            if (parentId != null && parentId > 0) {
                Glossary parent = glossaryRepository.findById(parentId)
                        .orElseThrow(() -> new IllegalArgumentException("Parent glossary not found: " + parentId));

                // (khuyến nghị) kiểm tra cùng tenant
                if (parent.getTenant() != null && tenant != null
                        && !parent.getTenant().getTenantId().equals(tenant.getTenantId())) {
                    throw new IllegalStateException("Parent glossary không thuộc tenant hiện tại");
                }

                Integer parentLevel = parent.getLevel() == null ? 0 : parent.getLevel();
                glossary.setLevel(parentLevel + 1);
                glossary.setGlossaryParent(parent);
            } else {
                // root node
                glossary.setLevel(1);
                glossary.setGlossaryParent(null);
            }

            GlossaryManage manage = new GlossaryManage();
            manage.setTenant(tenant);
            manage = glossaryManageRepository.save(manage);

            glossary.setGlossaryManage(manage);
            Glossary savedGlossary = glossaryRepository.save(glossary);

            manage.setGlossary(savedGlossary);

            activityLogRepository.save(new ActivityLog(1, ip, 67L, "admin",
                    "admin insert tag start", new Date(), "POST"));

            activityLogRepository.save(new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST"));

            return ResponseEntity.ok(new MessageResponse(Status.SUCCESS, "Insert Glossary success", false, true));

        } catch (Exception e) {
            logger.error("error: {}", e.getMessage());
            activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST"));
            return ResponseHelper.getResponseSearchMess(
                    HttpStatus.BAD_REQUEST,
                    new ResponseMess(50, "Có lỗi sảy ra , thêm mới thất bại")
            );
        }
    }

    @Override
    public ResponseEntity<?> update(GlossaryUpdateDto dto, String ip) {
        int type = 1;
        String content = "admin update Glossary start";
        try {
            Glossary existingGlossary = glossaryRepository.findById(dto.getId())
                    .orElseThrow(() -> new RuntimeException("Glossary not found"));

            if (dto.getName() != null) {
                existingGlossary.setName(dto.getName());
            }

            existingGlossary.setName(dto.getName());
            existingGlossary.setDescription(dto.getDescription());
            existingGlossary.setUpdateDate(new Date());

            Glossary updatedGlossary = glossaryRepository.save(existingGlossary);

            logger.info("Update Glossary success, id={}", updatedGlossary.getId());
            activityLogRepository.save(new ActivityLog(type, ip, 67L, "admin", content, new Date(), "PUT"));

            return ResponseEntity.ok(new MessageResponse(Status.SUCCESS, "Update Glossary success", false, true));
        } catch (Exception e) {
            logger.error("error: {}", e.getMessage());
            activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "PUT"));
            return ResponseHelper.getResponseSearchMess(
                    HttpStatus.BAD_REQUEST,
                    new ResponseMess(50, "Cập nhật thất bại")
            );
        }
    }

@Override
@Transactional(rollbackFor = Exception.class)
public ResponseEntity<?> delete(DeleteDto dto, String ip) {
    final int type = 1;
    final String content = "admin delete Glossary start";

    Long id = (dto != null) ? dto.getId() : null;
    if (id == null) {
        logger.warn("Delete glossary failed: id is null");
        return ResponseHelper.getResponseSearchMess(
                HttpStatus.BAD_REQUEST,
                new ResponseMess(50, "Id is required")
        );
    }

    try {
        // 1) Tìm glossary theo id
        Glossary glossary = glossaryRepository.findById(id).orElse(null);
        if (glossary == null) {
            logger.warn("Delete glossary failed, id={} not found", id);
            return ResponseHelper.getResponseSearchMess(
                    HttpStatus.BAD_REQUEST,
                    new ResponseMess(0, "Id does not exist")
            );
        }

        // 2) Ngắt liên kết OneToOne trước để tránh lỗi FK khi xóa GlossaryManage
        GlossaryManage gm =  glossaryManageRepository.findByGlossary(glossary);
        if (gm != null) {
            // Ngắt FK ở bản ghi glossary trước
            glossary.setGlossaryManage(null);
            glossaryRepository.saveAndFlush(glossary); // đảm bảo cột glossary_manage_id đã NULL ở DB

            // Xóa gm -> các list con có orphanRemoval sẽ tự xóa
            glossaryManageRepository.deleteGlossaryManageById(gm.getId());
            logger.info("Deleted glossaryManage id={} for glossary id={}", gm.getId(), id);
        }

        // 3) Xóa glossary
        glossaryRepository.delete(glossary);
//        glossaryRepository.flush();
        logger.info("Delete glossary success, id={}", id);

        // 4) Ghi activity log
        activityLogRepository.save(new ActivityLog(type, ip, 67L, "admin", content, new Date(), "DELETE"));

        return ResponseEntity.ok(new MessageResponse(Status.SUCCESS, "Delete glossary success", false, true));

    } catch (org.springframework.dao.DataIntegrityViolationException dive) {
        // Có entity khác đang tham chiếu glossary / gm
        logger.error("Delete glossary conflict for id {}: {}", (dto != null ? dto.getId() : null), dive.getMessage(), dive);
        activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "DELETE"));
        return ResponseHelper.getResponseSearchMess(
                HttpStatus.CONFLICT,
                new ResponseMess(49, "Không thể xóa do đang được tham chiếu")
        );
    } catch (Exception e) {
        logger.error("Delete glossary error for id {}: {}", (dto != null ? dto.getId() : null), e.getMessage(), e);
        activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "DELETE"));
        return ResponseHelper.getResponseSearchMess(
                HttpStatus.BAD_REQUEST,
                new ResponseMess(50, "Yêu cầu không hợp lệ")
        );
    }
}

    @Override
    public ResponseEntity<?> getSearch(Long id, String keyword, String ip, int page, int pageSize) {
        String content = "admin get list glossary manage";
        try {
            String keywordLower = Optional.ofNullable(keyword).orElse("").toLowerCase().trim();

            if (id == null) {
                return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST, new ResponseMess(50, "Id is required"));

            }

                // Lọc theo ID
                Optional<Glossary> glossary = glossaryRepository.findById(id);


                if (!glossary.isPresent()) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(new ResponseMess(404, "Glossary not found"));
                }
                GlossaryManage glossaryManage1 = filterGlossary(glossary.get().getGlossaryManage(), keywordLower);
                glossary.get().setGlossaryManage(glossaryManage1);
            GlossaryResponseDTO dtoList = mapToGlossaryResponseDTO(glossary.get());

            return ResponseHelper.buildResponse(dtoList,HttpStatus.OK);
        } catch (Exception e) {
            logger.error("Error in getlist: {}", e.getMessage(), e);
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "DELETE");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(
                    HttpStatus.EXPECTATION_FAILED,
                    new ResponseMess(50, "Error occurred")
            );
        }
    }

    @Override
    public ResponseEntity<?> mapGlossaryToRecord(GlossaryMapRequest dto) {
        final String content = "admin insert data";
        try {
            // 1) Validate glossary existence & get glossaryManage
            Glossary glossary = glossaryRepository.findById(dto.getGlossaryId())
                    .orElseThrow(() -> new IllegalArgumentException("glossary not found with ID: " + dto.getGlossaryId()));
            GlossaryManage gm = glossary.getGlossaryManage();
            if (gm == null) {
                throw new IllegalStateException("glossaryManage is null for glossary ID: " + dto.getGlossaryId());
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
                    inserted = doBatchInsertLong(SQL_INS_APP, gm.getId(), appIds);
                    break;
                }
                case DASHBROARDS: {
                    Set<Long> ids = parseToLongIds(dto.getSourceId(), "Dashbroards");
                    List<Dashbroards> dashboards = ensureAllFound(dashbroardsRepository.findAllById(ids), ids, "Dashbroards");
                    dashboards.forEach(db -> validateTypeField(db.getType(), AssetType.DASHBROARDS));

                    List<Long> dashIds = dashboards.stream().map(Dashbroards::getId).collect(Collectors.toList());
                    total = dashIds.size();
                    inserted = doBatchInsertLong(SQL_INS_DASHBOARD, gm.getId(), dashIds);
                    break;
                }
                case DATAWAREHOUSE: {
                    Set<Long> ids = parseToLongIds(dto.getSourceId(), "Datawarehouse");
                    List<Datawarehouse> dws = ensureAllFound(datawarehouseRepository.findAllById(ids), ids, "Datawarehouse");
                    dws.forEach(dw -> validateTypeField(dw.getType(), AssetType.DATAWAREHOUSE));

                    List<Long> dwIds = dws.stream().map(Datawarehouse::getId).collect(Collectors.toList());
                    total = dwIds.size();
                    inserted = doBatchInsertLong(SQL_INS_DATAWH, gm.getId(), dwIds);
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
                    inserted = doBatchInsertLong(SQL_INS_DATASOURCE, gm.getId(), dsiIds);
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
                    inserted = doBatchInsertString(SQL_INS_DATAFACTORY, gm.getId(), dfIds);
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
                    inserted = doBatchInsertString(SQL_INS_DATAFACTORY, gm.getId(), plIds);
                    break;
                }
                default:
                    throw new IllegalArgumentException("Unsupported type: " + type);
            }

            // Lưu WM nếu cần (không ảnh hưởng đến các bản ghi link)
            glossaryManageRepository.save(gm);

            int skipped = Math.max(0, total - inserted);
            return ResponseHelper.buildResponse(
                    String.format("Thêm tài nguyên thành công (inserted=%d, skipped=%d)", inserted, skipped),
                    HttpStatus.OK
            );

        } catch (DataIntegrityViolationException | ConstraintViolationException ex) {
            return ResponseHelper.getResponseSearchMess(
                    HttpStatus.OK, new ResponseMess(50, "Dữ liệu đã tồn tại hoặc vi phạm ràng buộc: " + rootCauseMessage(ex))
            );
        } catch (TransactionSystemException | PersistenceException ex1) {
            return ResponseHelper.getResponseSearchMess(
                    HttpStatus.OK, new ResponseMess(50, "Lỗi giao dịch: " + rootCauseMessage(ex1))
            );
        } catch (Exception e) {
            return ResponseHelper.getResponseSearchMess(
                    HttpStatus.OK, new ResponseMess(50, "Có lỗi xảy ra: " + e.getMessage())
            );
        }
    }


    /** Lấy root cause message gọn gàng */
    private String rootCauseMessage(Throwable t) {
        Throwable cur = t;
        while (cur.getCause() != null) cur = cur.getCause();
        return cur.getMessage() == null ? cur.toString() : cur.getMessage();
    }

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




    private Set<String> nonEmpty(Set<String> rawIds, String label) {
        if (rawIds == null || rawIds.isEmpty()) {
            throw new IllegalArgumentException(label + " IDs are empty");
        }
        return rawIds;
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



    private GlossaryManage filterGlossary(GlossaryManage glossaryManage, String keywordLower) {
        // Apps
        glossaryManage.setAppLinks(Optional.ofNullable(glossaryManage.getAppLinks()).orElse(Collections.emptyList())
                .stream()
                .filter(a -> Optional.ofNullable(a.getApp().getName()).orElse("").toLowerCase().contains(keywordLower)
                        || Optional.ofNullable(a.getApp().getDecscreption()).orElse("").toLowerCase().contains(keywordLower))
                .collect(Collectors.toList())
        );

        // Dashboards
        glossaryManage.setDashboardLinks(Optional.ofNullable(glossaryManage.getDashboardLinks()).orElse(Collections.emptyList())
                .stream()
                .filter(d -> Optional.ofNullable(d.getDashboard().getName()).orElse("").toLowerCase().contains(keywordLower)
                        || Optional.ofNullable(d.getDashboard().getDescription()).orElse("").toLowerCase().contains(keywordLower)
                        || Optional.ofNullable(d.getDashboard().getStatus()).orElse("").toLowerCase().contains(keywordLower))
                .collect(Collectors.toList())
        );

        // DataFactory
        glossaryManage.setDataFactoryLinks(Optional.ofNullable(glossaryManage.getDataFactoryLinks()).orElse(Collections.emptyList())
                .stream()
                .filter(df -> Optional.ofNullable(df.getDataFactory().getName()).orElse("").toLowerCase().contains(keywordLower)
                        || Optional.ofNullable(df.getDataFactory().getDescription()).orElse("").toLowerCase().contains(keywordLower))
                .collect(Collectors.toList())
        );

        // Datawarehouses
        glossaryManage.setDatawarehouseLinks(Optional.ofNullable(glossaryManage.getDatawarehouseLinks()).orElse(Collections.emptyList())
                .stream()
                .filter(dw -> Optional.ofNullable(dw.getDatawarehouse().getName()).orElse("").toLowerCase().contains(keywordLower)
                        || Optional.ofNullable(dw.getDatawarehouse().getDecscreption()).orElse("").toLowerCase().contains(keywordLower))
                .collect(Collectors.toList())
        );

        // DataSourceIntes
        glossaryManage.setDataSourceLinks(Optional.ofNullable(glossaryManage.getDataSourceLinks()).orElse(Collections.emptyList())
                .stream()
                .filter(ds -> Optional.ofNullable(ds.getDataSourceInte().getName()).orElse("").toLowerCase().contains(keywordLower))
                .collect(Collectors.toList())
        );
        return  glossaryManage;

    }

    private GlossaryResponseDTO mapToGlossaryResponseDTO(Glossary g) {
        GlossaryResponseDTO dto = new GlossaryResponseDTO();
        dto.setId(g.getId());
        dto.setName(g.getName());
        dto.setDateCreated(g.getCreateDate());
        dto.setDateModified(g.getUpdateDate());
        dto.setDescription(g.getDescription());
        dto.setParent(toGlossaryDto(g));

        GlossaryManage gm = g.getGlossaryManage();
        if (gm != null) {
            GlossaryManageDto m = new GlossaryManageDto();
            m.setId(gm.getId());

            // apps (List<GlossaryManageApp> -> Set<G_AppsDto>)
            m.setApps(
                    Optional.ofNullable(gm.getAppLinks())
                            .orElseGet(java.util.Collections::emptyList)
                            .stream()
                            .map(this::toAppsDto)              // GlossaryManageApp -> G_AppsDto
                            .filter(Objects::nonNull)
                            .collect(Collectors.toSet())
            );

            // dashboards (List<GlossaryMagageDashboard> -> Dashbroards -> G_DashboardDto)
            m.setDashbroards(
                    Optional.ofNullable(gm.getDashboardLinks())
                            .orElseGet(java.util.Collections::emptyList)
                            .stream()
                            .filter(Objects::nonNull)
                            .map(this::toDashbroardsDto)
                            .collect(Collectors.toSet())
            );

            // datawarehouses (List<GlossaryManageDatawarehouse> -> Datawarehouse -> G_DatawarehousesDto)
            m.setDatawarehouses(
                    Optional.ofNullable(gm.getDatawarehouseLinks())
                            .orElseGet(java.util.Collections::emptyList)
                            .stream()

                            .filter(Objects::nonNull)
                            .map(this::toDatawarehouseDto)
                            .collect(Collectors.toSet())
            );

            // data factories (List<GlossaryManageDataFactory> -> DataFactory -> G_DataFactoryDto)
            m.setDataFactoryDtos(
                    Optional.ofNullable(gm.getDataFactoryLinks())
                            .orElseGet(java.util.Collections::emptyList)
                            .stream()
//                            .map(GlossaryManageDataFactory::getDataFactory)
                            .filter(Objects::nonNull)
                            .map(this::toDataFactoryDto)
                            .collect(Collectors.toSet())
            );
            m.setDataSourceIntes(
                    Optional.ofNullable(gm.getDataSourceLinks())
                            .orElseGet(Collections::emptyList)
                            .stream()
                            .filter(Objects::nonNull)
                            .map(this::toDataSourceInteDtoFromLink)
                            .collect(Collectors.toSet())
            );

            dto.setGlossaryManage(m);
        }

        return dto;
    }


    /* ===================== Helpers ===================== */



    private G_AppsDto toAppsDto(GlossaryManageApp link) {
        if (link == null) return null;
        Apps a = link.getApp();
        if (a == null) return null;

        G_AppsDto dto = new G_AppsDto();
        dto.setId(a.getId());
        dto.setName(a.getName());
        dto.setDecscreption(a.getDecscreption());
        dto.setDateCreated(a.getDateCreated());
        dto.setDateModified(a.getDateModified());
        // Nếu cần thêm tagManageId từ link, mở rộng G_AppsDto rồi set vào đây
        dto.setReferenceId(String.valueOf(link.getId()));
        return dto;
    }


    //
    private G_DashboardDto toDashbroardsDto(GlossaryMagageDashboard link) {
        if (link == null) return null;
        Dashbroards x = link.getDashboard();
        if (x == null) return null;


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
    private G_DatawarehousesDto toDatawarehouseDto(GlossaryManageDatawarehouse link ) {
        if (link == null) return null;
        Datawarehouse w = link.getDatawarehouse();
        if (w == null) return null;

        G_DatawarehousesDto d = new G_DatawarehousesDto();
        d.setId(w.getId());
        d.setName(w.getName());
        d.setDecscreption(w.getDecscreption());
        d.setDateCreated(w.getDateCreated());
        d.setDateModified(w.getDateModified());
        return d;
    }

    private G_DataFactoryDto toDataFactoryDto(GlossaryManageDataFactory link ) {

        if (link == null) return null;
        DataFactory d  = link.getDataFactory();
        if (d == null) return null;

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

    private  DataSourceInteGetlistDto toDataSourceInteDtoFromLink(GlossaryManageDataSourceInte  link) {
        if (link == null) return null;
        DataSourceInte s = link.getDataSourceInte();
        if (s == null) return null;

        return DataSourceInteGetlistDto.builder()
                .id(s.getId())
                .name(s.getName())
                .ds_type(s.getDataSource_type())
                .engine(s.getEngine() != null ? s.getEngine() : null)
                .url(s.getUrl()) // cân nhắc ẩn nếu nhạy cảm
                .referenceId(String.valueOf(link.getId()))
                .build();
    }

    private GlossaryDto toGlossaryDto(Glossary link) {
        if (link == null) return null;
        GlossaryDto dto = new GlossaryDto();
       if(link.getGlossaryParent() != null){
           dto.setDescription(link.getGlossaryParent().getDescription());
           dto.setParentId(link.getGlossaryParent().getId());
           dto.setName(link.getGlossaryParent().getName());
       }
//        dto.setIsActive(link.getGlossaryParent);
        return dto;
    }


    @Transactional

    public ResponseEntity<?> removeData(GlossaryRemoveDataDto dto, String ip) {
        try {
            // 1) Validate glossary
            if (dto == null || dto.getGlossaryId() == null) {
                throw new IllegalArgumentException("workspaceId must not be null");
            }
            Glossary glossary = glossaryRepository.findById(dto.getGlossaryId())
                    .orElseThrow(() -> new IllegalArgumentException("Workspace not found with ID: " + dto.getGlossaryId()));
            GlossaryManage wm = glossary.getGlossaryManage();
            if (wm == null) {
                throw new IllegalStateException("WorkspaceManage is null for workspace ID: " + dto.getGlossaryId());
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
            // EXECUTE_FAILED (-3) -> bỏ qua hoặc log
        }
        return total;
    }

    private Set<String> cleanRefIds(Set<String> ids) {
        if (ids == null) return Collections.emptySet();
        return ids.stream()
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }


}
