package bkav.com.springboot.services.impl;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.config.EnableTenantFilter;
import bkav.com.springboot.models.Dto.ResponseMess;
import bkav.com.springboot.models.Dto.TenantDto;
import bkav.com.springboot.models.Dto.TenantIDRequestDto;
import bkav.com.springboot.models.Dto.TenantRequestDto;
import bkav.com.springboot.models.Entities.ActivityLog;
import bkav.com.springboot.models.Entities.Tenant;
import bkav.com.springboot.models.mapper.TenantMapper;
import bkav.com.springboot.payload.response.MessageResponse;
import bkav.com.springboot.payload.util.Message;
import bkav.com.springboot.payload.util.Status;
import bkav.com.springboot.repository.ActivityLogRepository;
import bkav.com.springboot.repository.TenantRepository;
import bkav.com.springboot.services.TenantService;
import bkav.com.springboot.tenant.TenantContextHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static jxl.biff.FormatRecord.logger;

@Service
public class TenantServiceImpl implements TenantService {

    private static final Logger logger = LoggerFactory.getLogger(TenantServiceImpl.class);

    @Autowired
    private  TenantRepository repository;

    @Autowired
    ActivityLogRepository activityLogRepository;

    @Autowired
    private TenantRepository tenantRepository;


    @EnableTenantFilter
    @Override
    public Object getAll(String name, Boolean isActive, int pageIdx, int pageSize, String ip) {
        int type = 1;
        String content = "admin license get all";

        try {
            Pageable paging = PageRequest.of(Math.max(pageIdx, 0), pageSize);

            Page<Tenant> page = tenantRepository.fullSearchTenantsAndName(
                    (name != null && !name.trim().isEmpty()) ? name.trim() : null,
                    isActive,
                    TenantContextHolder.getTenantId(),
                    paging
            );

            List<TenantDto> results = page.getContent()
                    .stream()
                    .map(TenantMapper::toDto)
                    .collect(Collectors.toList());

            activityLogRepository.save(new ActivityLog(type, ip, 67L, "admin", content, new Date(), "GET"));
            return ResponseHelper.getResponses(results, page.getTotalElements(), page.getTotalPages(), HttpStatus.OK);

        } catch (Exception e) {
            logger.error("Search tenant error: {}", e.getMessage(), e);
            activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET"));
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }


    @Override
    public ResponseEntity<Tenant> getById(String id) {
        return null;
    }


    @Override
    public ResponseEntity<?> update(TenantIDRequestDto dto, String ip) {
        String content = "admin tenant update";
        int type = 1;

        try {
            logger.info("Update method tenant start!");

            Tenant tenant = tenantRepository.findById(dto.getTenantId())
                    .orElseThrow(() -> new RuntimeException("tenant not found"));

            // Kiểm tra nếu tên bị trùng nhưng không phải của bản ghi hiện tại
            if (tenantRepository.existsByName(dto.getName()) && !tenant.getName().equals(dto.getName())) {
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(2, "Tên đã tồn tại"));
            }

            // Cập nhật dữ liệu từ DTO
            tenant.setName(dto.getName());
            tenant.setAddress(dto.getAddress());
            tenant.setEmail(dto.getEmail());
            tenant.setPhone(dto.getPhone());
            tenant.setGroupAgency(dto.getGroupAgency());
            tenant.setIdentifier(dto.getIdentifier());
            tenant.setIsActive(dto.getIsActive());

            tenantRepository.save(tenant);

            logger.info("Tenant updated successfully: {}", tenant.getName());

            // Ghi log
            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "PUT");
            activityLogRepository.save(activityLogSave);

            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "UPDATE SUCCESSFULLY"));

        } catch (RuntimeException e) {
            logger.error("Runtime error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "PUT");
            activityLogRepository.save(activityLogSave);

            return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST, new ResponseMess(1, e.getMessage()));

        } catch (Exception e) {
            logger.error("Error exception: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "PUT");
            activityLogRepository.save(activityLogSave);

            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error exception"));
        }
    }



    @Override
    public ResponseEntity<?> delete(String tenantId, String ip) {
        String content = "admin license deleted !";
        int type = 1;

        try {
            logger.info("Delete method License start !");
            Tenant tenant = tenantRepository.findById(tenantId)
                    .orElseThrow(() -> new RuntimeException("Tenant not found"));

            // 👉 Thay vì xóa, chỉ cập nhật trạng thái
            tenant.setIsActive(false);
            tenantRepository.save(tenant);

            logger.info("Tenant deactivated (is_active = false) with id: {}", tenantId);

            ActivityLog log = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "DELETE");
            activityLogRepository.save(log);

            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "DEACTIVATED SUCCESSFULLY"));

        } catch (DataIntegrityViolationException e) {
            logger.error("Foreign key constraint prevents deletion: {}", e.getMessage());
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(2, "Không thể xóa vì có dữ liệu liên kết."));
        } catch (RuntimeException e) {
            logger.error("Runtime Error when deactivating tenant: {}", e.getMessage());
            ActivityLog log = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "DELETE");
            activityLogRepository.save(log);
            return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST, new ResponseMess(1, e.getMessage()));
        } catch (Exception e) {
            logger.error("Unexpected Error when deactivating tenant: ", e);
            ActivityLog log = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "DELETE");
            activityLogRepository.save(log);
            return ResponseHelper.getResponseSearchMess(HttpStatus.EXPECTATION_FAILED, new ResponseMess(50, "Error excepted"));
        }
    }


    @Override
    public boolean exists(String tenantId) {
        return false;
    }

    @Override
    public Tenant findByTenantId(String tenantId) {
        return null;
    }

    @Override
    public ResponseEntity<?> insert(TenantRequestDto dto, String ip) {
        String content = "admin insert tenant";
        int type = 1;

        try {
            // Kiểm tra tên đã tồn tại chưa
            Optional<Tenant> tenantName = tenantRepository.findByName(dto.getName());
            if (tenantName.isPresent()) {
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(200, "Tên đã tồn tại"));
            }

            // Lấy tên database cuối cùng để sinh tên tiếp theo
            List<String> dbNames = tenantRepository.findLastDbName();
            String lastDbName = dbNames.isEmpty() ? null : dbNames.get(0);

            int nextNumber = 1;
            if (lastDbName != null && lastDbName.startsWith("hosp") && lastDbName.endsWith("_db")) {
                try {
                    String numberPart = lastDbName.substring(4, lastDbName.length() - 3);
                    nextNumber = Integer.parseInt(numberPart) + 1;
                } catch (NumberFormatException | IndexOutOfBoundsException e) {
                    // fallback giữ nguyên nextNumber = 1
                }
            }

            // Tạo đối tượng Tenant
            Tenant tenant = new Tenant();
            tenant.setName(dto.getName());
            tenant.setAddress(dto.getAddress());
            tenant.setEmail(dto.getEmail());
            tenant.setPhone(dto.getPhone());
            tenant.setIdentifier(dto.getIdentifier());
            tenant.setGroupAgency(dto.getGroupAgency());
            tenant.setDbName("hosp" + nextNumber + "_db");
            tenant.setDbType(Tenant.DbType.shared);
            tenant.setSchemaName("hosp" + nextNumber + "_schema");
            tenant.setStatus(Tenant.Status.active);
            tenant.setIsActive(true);

            // Lưu tenant
            tenantRepository.save(tenant);
            logger.info("Tenant inserted successfully: {}", tenant.getName());

            // Ghi log
            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLogSave);

            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "INSERT SUCCESSFULLY"));

        } catch (Exception e) {
            logger.error("error" + e.getMessage());

            // Ghi log lỗi
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLogSave);

            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error excepted"));
        }
    }

}
