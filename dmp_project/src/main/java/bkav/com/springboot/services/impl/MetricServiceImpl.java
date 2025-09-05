package bkav.com.springboot.services.impl;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.config.EnableTenantFilter;
import bkav.com.springboot.models.Dto.*;
import bkav.com.springboot.models.Dto.DataSourceDto.DataSourceGetDto;
import bkav.com.springboot.models.Dto.GlossaryDto.G_DataFactoryDto;
import bkav.com.springboot.models.Entities.*;
import bkav.com.springboot.models.Entities.DataSource.DataSourceInte;
import bkav.com.springboot.models.Enum.AssetType;
import bkav.com.springboot.models.mapper.MetricManageMapper;
import bkav.com.springboot.models.mapper.MetricMapper;
import bkav.com.springboot.payload.response.MessageResponse;
import bkav.com.springboot.payload.util.Message;
import bkav.com.springboot.payload.util.Status;
import bkav.com.springboot.repository.*;
import bkav.com.springboot.repository.DataSource.DataSourceInteRepository;
import bkav.com.springboot.services.MetricService;
import bkav.com.springboot.tenant.TenantContextHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class MetricServiceImpl implements MetricService {

    @Autowired
    private MetricRepository metricRepository;

    @Autowired
    private ActivityLogRepository activityLogRepository;

    @Autowired
    private MetricMapper metricMapper;

    private static final Logger logger = LoggerFactory.getLogger(MetricServiceImpl.class);

    @Autowired
    private TenantRepository tenantRepository;

    @Autowired
    private MetricManageRepository metricManageRepository;

    @Autowired
    private MetricManageMapper metricManageMapper;
    @Autowired
    private AppsRepository appsRepository;
    @Autowired
    private DashbroardsRepository dashbroardsRepository;
    @Autowired
    private DatawarehouseRepository datawarehouseRepository;
    @Autowired
    private DataSourceInteRepository dataSourceInteRepository;
    @Autowired
    private DataFactoryRepository dataFactoryRepository;

    @Override
    @EnableTenantFilter
    public ResponseEntity<?> getList(Long id, String keyword, String ip, int page, int size) {
        int type = 1;
        String content = "admin get list metrics start";
        try {
            Pageable paging = PageRequest.of(page, size);
            Page<Metric> metricPage;

            metricPage = metricRepository.findByIDAndTenant(
                    id,
                    TenantContextHolder.getTenantId(),
                    paging
            );

            List<MetricResponseDTO> results = metricMapper.toDtoList(metricPage.getContent());

            if (keyword != null && !keyword.trim().isEmpty()) {
                String lowerKeyword = keyword.trim().toLowerCase();

                for (MetricResponseDTO dto : results) {
                    MetricManageDTO manage = metricManageMapper.toDto(
                            metricPage.getContent()
                                    .stream()
                                    .filter(m -> m.getId().equals(dto.getId()))
                                    .findFirst()
                                    .map(Metric::getMetricManage)
                                    .orElse(null)
                    );
                    dto.setMetricManageDTO(manage);

                    if (manage == null) continue;

                    // Lọc Dashboards
                    manage.setDashboards(filterObjectList(
                            manage.getDashboards(),
                            lowerKeyword,
                            DashboardsDto::getName,
                            DashboardsDto::getDescription
                    ));

                    // Lọc Datawarehouses
                    manage.setDatawarehouses(filterObjectList(
                            manage.getDatawarehouses(),
                            lowerKeyword,
                            DatawarehouseDto::getName,
                            DatawarehouseDto::getDecscreption // giữ nguyên field name trong DTO
                    ));

                    // Lọc Apps
                    manage.setApps(filterObjectList(
                            manage.getApps(),
                            lowerKeyword,
                            AppsDto::getName,
                            AppsDto::getDecscreption
                    ));

                    // Lọc DataFlows
                    manage.setDataFactories(filterObjectList(
                            manage.getDataFactories(),
                            lowerKeyword,
                            G_DataFactoryDto::getName,
                            G_DataFactoryDto::getDescription
                    ));


                    // Lọc DataSourceIntes
                    manage.setDataSourceIntes(filterObjectList(
                            manage.getDataSourceIntes(),
                            lowerKeyword,
                            DataSourceGetDto::getName
                    ));
                }

                // Giữ lại các TagResponseDTO mà ít nhất một list con có kết quả
                results = results.stream()
                        .filter(dto -> {
                            MetricManageDTO m = dto.getMetricManageDTO();
                            return notEmpty(m.getDashboards())
                                    || notEmpty(m.getDatawarehouses())
                                    || notEmpty(m.getApps())
                                    || notEmpty(m.getDataFactories())
                                    || notEmpty(m.getDataSourceIntes());
                        })
                        .collect(Collectors.toList());
            }

            logger.info("Get list metric success page: {} size: {}", page, size);
            activityLogRepository.save(new ActivityLog(type, ip, 101L, "admin", content, new Date(), "GET"));

            return ResponseHelper.getResponses(results, metricPage.getTotalElements(), metricPage.getTotalPages(), HttpStatus.OK);
        } catch (Exception e) {
            logger.error("error: {}", e.getMessage(), e);
            activityLogRepository.save(new ActivityLog(0, ip, 101L, "admin", content, new Date(), "GET"));
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

    private boolean notEmpty(List<?> list) {
        return list != null && !list.isEmpty();
    }

    // Hàm filter như bạn đã có
    private <T> List<T> filterObjectList(List<T> list, String keyword, Function<T, String>... fieldExtractors) {
        if (list == null || keyword == null || keyword.trim().isEmpty()) {
            return list;
        }
        String lowerKeyword = keyword.toLowerCase();
        return list.stream()
                .filter(item -> {
                    for (Function<T, String> extractor : fieldExtractors) {
                        String value = extractor.apply(item);
                        if (value != null && value.toLowerCase().contains(lowerKeyword)) {
                            return true;
                        }
                    }
                    return false;
                })
                .collect(Collectors.toList());
    }

    @Override
    public ResponseEntity<?> insert(MetricCreateDTO dto, String ip) {
        int type = 1;
        String content = "admin insert metric start";
        try {
            Tenant tenant = tenantRepository.findById(TenantContextHolder.getTenantId())
                    .orElseThrow(() -> new RuntimeException("Tenant not found"));
            Metric metric = metricMapper.toEntity(dto);
            metric.setDateCreated(new Date());
            metric.setDateModified(new Date());
            metric.setIsActive(true);
            metric.setTenant(tenant);

            metricRepository.save(metric);
            logger.info("Insert metric success, name={}", metric.getName());

            MetricManage metricManage = new MetricManage();
            metricManage.setMetric(metric);
            metricManage.setTenant(tenant);
            metricManageRepository.save(metricManage);
            logger.info("Insert metric manage success, name={}", metric.getName());

            activityLogRepository.save(new ActivityLog(type, ip, 101L, "admin", content, new Date(), "POST"));

            return ResponseEntity.ok(new MessageResponse(Status.SUCCESS, "Insert metric success", false, true));
        } catch (Exception e) {
            logger.error("error: {}", e.getMessage(), e);
            activityLogRepository.save(new ActivityLog(0, ip, 101L, "admin", content, new Date(), "POST"));
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

    @Override
    public ResponseEntity<?> update(MetricUpdateDto dto, String ip) {
        int type = 1;
        String content = "admin update metric start";
        try {
            Metric existing = metricRepository.findById(dto.getId())
                    .orElseThrow(() -> new RuntimeException("Metric not found"));

            if (dto.getName() != null) {
                existing.setName(dto.getName());
            }
            existing.setIsActive(dto.getIsActive());
            existing.setDateModified(new Date());

            metricRepository.save(existing);

            logger.info("Update metric success, id={}", dto.getId());
            activityLogRepository.save(new ActivityLog(type, ip, 101L, "admin", content, new Date(), "PUT"));

            return ResponseEntity.ok(new MessageResponse(Status.SUCCESS, "Update metric success", false, true));
        } catch (Exception e) {
            logger.error("error: {}", e.getMessage(), e);
            activityLogRepository.save(new ActivityLog(0, ip, 101L, "admin", content, new Date(), "PUT"));
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

    @Override
    public ResponseEntity<?> delete(Long id, String ip) {
        int type = 1;
        String content = "admin delete metric start";
        try {
            Metric metric = metricRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Metric not found"));

            MetricManage metricManage = metricManageRepository.findByMetric((metric));
            metricManageRepository.delete(metricManage);
            metricRepository.delete(metric);

            logger.info("Delete metric success, id={}", id);
            activityLogRepository.save(new ActivityLog(type, ip, 101L, "admin", content, new Date(), "DELETE"));

            return ResponseEntity.ok(new MessageResponse(Status.SUCCESS, "Delete metric success", false, true));
        } catch (Exception e) {
            logger.error("error: {}", e.getMessage(), e);
            activityLogRepository.save(new ActivityLog(0, ip, 101L, "admin", content, new Date(), "DELETE"));
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

    @Override
    public ResponseEntity<?> mapMetricToRecord(MetricMapRequest request) {
        try {
            AssetType type = AssetType.fromString(request.getType());
            if (type == null) {
                return ResponseHelper.getResponseSearchMess(
                        HttpStatus.OK,
                        new ResponseMess(50, "Invalid type: " + request.getType())
                );
            }

            String sourceId = request.getSourceId();

            // 1) Lấy Metric và MetricManage (tạo nếu chưa có)
            Metric metric = metricRepository.findById(request.getMetricId())
                    .orElseThrow(() -> new IllegalArgumentException("Metric not found: " + request.getMetricId()));

            MetricManage mm = metric.getMetricManage();
            if (mm == null) {
                mm = new MetricManage();
                mm = metricManageRepository.save(mm);
                metric.setMetricManage(mm);
                // nếu cascade chưa đúng thì save metric cho chắc
                metricRepository.save(metric);
            }

            // 2) Switch theo type để set MetricManage vào bản ghi tương ứng
            switch (type) {
                case APP: {
                    Apps item = appsRepository.findById(Long.valueOf(sourceId))
                            .orElseThrow(() -> new IllegalArgumentException("App not found: " + sourceId));
                    validateTypeField(item.getType(), AssetType.APP);
//                    if (item.getDomainManage() != null){
//                        return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Đã tồn tại trong Metric"));
//                    }

                    item.setMetricManage(mm);
                    appsRepository.save(item);
                    break;
                }
                case DASHBROARDS: {
                    Dashbroards item = dashbroardsRepository.findById(Long.valueOf(sourceId))
                            .orElseThrow(() -> new IllegalArgumentException("Dashbroards not found: " + sourceId));
                    validateTypeField(item.getType(), AssetType.DASHBROARDS);
//                    if (item.getDomainManage() != null){
//                        return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Đã tồn tại trong Metric"));
//                    }
                    item.setMetricManage(mm);
                    dashbroardsRepository.save(item);
                    break;
                }

                case DATAFLOWS: {
                    DataFactory item = dataFactoryRepository.findByIdAndType(sourceId, "DataFlow")
                            .orElseThrow(() -> new IllegalArgumentException("DataFlows not found: " + sourceId));
                    validateTypeField(item.getType(), AssetType.DATAFLOWS);
                    if (item.getMetricManage() != null){
                        return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Đã tồn tại trong Metric"));
                    }
                    item.setMetricManage(mm);
                    dataFactoryRepository.save(item);
                    break;
                }
                case DATAPIPELINES: {
                    DataFactory item = dataFactoryRepository.findByIdAndType(sourceId, "Pipeline")
                            .orElseThrow(() -> new IllegalArgumentException("Datapipelines not found: " + sourceId));
                    validateTypeField(item.getType(), AssetType.DATAPIPELINES);
                    if (item.getMetricManage() != null){
                        return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Đã tồn tại trong Metric"));
                    }
                    item.setMetricManage(mm);
                    dataFactoryRepository.save(item);
                    break;
                }

                case DATAWAREHOUSE: {
                    Datawarehouse item = datawarehouseRepository.findById(Long.valueOf(sourceId))
                            .orElseThrow(() -> new IllegalArgumentException("Datawarehouse not found: " + sourceId));
                    validateTypeField(item.getType(), AssetType.DATAWAREHOUSE);
                    if (item.getMetricManage() != null){
                        return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Đã tồn tại trong Metric"));
                    }
                    item.setMetricManage(mm);
                    datawarehouseRepository.save(item);
                    break;
                }
                case DATASOURCE: {
                    DataSourceInte item = dataSourceInteRepository.findById(Long.valueOf(sourceId))
                            .orElseThrow(() -> new IllegalArgumentException("DataSource not found: " + sourceId));
                    // DataSourceInte dùng field dataSource_type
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

            return ResponseHelper.buildResponse("Thêm metric cho tài nguyên thành công", HttpStatus.OK);

        } catch (Exception e) {
            return ResponseHelper.getResponseSearchMess(
                    HttpStatus.OK,
                    new ResponseMess(50, "Có lỗi xảy ra")
            );
        }
    }

    private void validateTypeField(String actual, AssetType expected) {
        if (actual == null || !actual.equalsIgnoreCase(expected.getLabel())) {
            throw new IllegalStateException("Type mismatch: expected " + expected.getLabel() + ", got: " + actual);
        }
    }


}
