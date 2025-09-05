package bkav.com.springboot.services.impl.DataSource;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.models.Dto.DataflowsInsertDto;
import bkav.com.springboot.models.Dto.ResponseMess;
import bkav.com.springboot.models.Entities.ActivityLog;
import bkav.com.springboot.models.Entities.Datawarehouse;
import bkav.com.springboot.models.Entities.Tenant;
import bkav.com.springboot.payload.response.MessageResponse;
import bkav.com.springboot.payload.util.Message;
import bkav.com.springboot.payload.util.Status;
import bkav.com.springboot.repository.ActivityLogRepository;
import bkav.com.springboot.repository.DatawarehouseRepository;
import bkav.com.springboot.repository.TenantRepository;
import bkav.com.springboot.services.DatawarehouseService;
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

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class DatawarehouseServiceImpl implements DatawarehouseService {
    private static final Logger logger = LoggerFactory.getLogger(DatawarehouseServiceImpl.class);

    @Autowired
    ActivityLogRepository activityLogRepository;

    @Autowired
    private DatawarehouseRepository datawarehouseRepository;

    @Autowired
    private TenantRepository tenantRepository;

    @Override
    public ResponseEntity<?> insert(DataflowsInsertDto dto, String ip) {
        int type = 1;
        String content = "admin insert license";
        try {
            logger.info("Insert method License start !");
            if (datawarehouseRepository.existsByName(dto.getName())) {
                return ResponseEntity.badRequest().body(new MessageResponse(Status.FAIL, "Tên đã tồn tại!", false, true));
            }
            Datawarehouse datawarehouse = new Datawarehouse();
            datawarehouse.setName(dto.getName());
            datawarehouse.setDecscreption(dto.getDescription());
            datawarehouse.setDateCreated(new Date());
            datawarehouse.setDateModified(new Date());

            Tenant tenant = new Tenant();
            tenant = tenantRepository.findById(TenantContextHolder.getTenantId())
                    .orElseThrow(() -> new RuntimeException("Tenant not found with ID: " + TenantContextHolder.getTenantId()));
            datawarehouse.setTenant(tenant);

            datawarehouseRepository.save(datawarehouse);

            logger.info("Apps inserted successfully: {}",datawarehouse.getName());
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
    public ResponseEntity<?> update(DataflowsInsertDto dto, Long id, String ip) {
        String content = "admin apps update";
        int type = 1;
        try {
            logger.info("Update method apps start !");
            Datawarehouse datawarehouse = datawarehouseRepository.findById(id).orElseThrow(() -> new RuntimeException("apps not found"));
            if (datawarehouseRepository.existsByName(dto.getName())) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(new MessageResponse(Status.FAIL, "Tên đã tồn tại!", false, true));
            }
            datawarehouse.setName(dto.getName());
            datawarehouse.setDecscreption(dto.getDescription());
            datawarehouse.setDateModified(new Date());
            datawarehouse.setDateCreated(new Date());
            datawarehouseRepository.save(datawarehouse);
            logger.info("insert success activity log");
            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "PUT");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "UPDATE SUCCESSFULLY"));
        }catch (RuntimeException e) {
            logger.error("Error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "DELETE");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST, new ResponseMess(1, e.getMessage()));
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0,ip, 67L, "admin", content, new Date(), "PUT");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50,"Error exception"));
        }
    }

    @Override
    public ResponseEntity<?> delete(Long id, String ip) {
        String content = "admin Apps deleted !";
        int type = 1;
        try {
            logger.info("Delete method Apps start !");
            Datawarehouse datawarehouse = datawarehouseRepository.findById(id).orElseThrow(() -> new RuntimeException("Apps not found"));
            datawarehouseRepository.delete(datawarehouse);
            logger.info("License deleted successfully with id: {}", id);
            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "DELETE");
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "DELETE SUCCESSFULLY"));
        }catch (RuntimeException e) {
            logger.error("Error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "DELETE");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST, new ResponseMess(1, e.getMessage()));
        } catch (Exception e) {
            logger.error("error" + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0,ip, 67L, "admin", content, new Date(), "DELETE");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.EXPECTATION_FAILED, new ResponseMess(50, "Error excepted"));
        }
    }

    @Override
    public ResponseEntity<?> getlist(Long id,String name ,String ip, int pageIdx, int pageSize) {
        int type = 1;
        String content = "admin get list start";
        try {
            List<Datawarehouse> results = new ArrayList<>();
            Pageable paging = PageRequest.of(pageIdx, pageSize);
            Page<Datawarehouse> datawarehousePage;
            if (id == null && name == null ) {
                datawarehousePage = datawarehouseRepository.findAll(paging);
                results = datawarehousePage.getContent();
                logger.info("All Apps not found");
                ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
                activityLogRepository.save(activityLogSave);
            }else {
                datawarehousePage = datawarehouseRepository.findDatawarehouse(id, name != null ? name.trim() : null, TenantContextHolder.getTenantId(), paging);
                results = datawarehousePage.getContent();
                logger.info("Fetching licenses with provided search parameters.");
            }
            logger.info("get list jobtitle success page: " + pageIdx + " size: " + pageSize);
            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponses(results,datawarehousePage.getTotalElements(), datawarehousePage.getTotalPages(), HttpStatus.OK);
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

}
