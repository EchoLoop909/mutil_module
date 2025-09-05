//package bkav.com.springboot.services.impl.DataSource;
//
//import bkav.com.springboot.ResHelper.ResponseHelper;
//import bkav.com.springboot.models.Dto.AppsInsertDto;
//import bkav.com.springboot.models.Dto.DataflowsInsertDto;
//import bkav.com.springboot.models.Dto.ResponseMess;
//import bkav.com.springboot.models.Entities.ActivityLog;
//import bkav.com.springboot.models.Entities.Apps;
//import bkav.com.springboot.models.Entities.Tenant;
//import bkav.com.springboot.payload.response.MessageResponse;
//import bkav.com.springboot.payload.util.Message;
//import bkav.com.springboot.payload.util.Status;
//import bkav.com.springboot.repository.ActivityLogRepository;
//import bkav.com.springboot.repository.AppsRepository;
//import bkav.com.springboot.repository.TenantRepository;
//import bkav.com.springboot.services.impl.AppsServiceImpl;
//import bkav.com.springboot.tenant.TenantContextHolder;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.PageRequest;
//import org.springframework.data.domain.Pageable;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.stereotype.Service;
//
//import java.util.ArrayList;
//import java.util.Date;
//import java.util.List;
//
//@Service
//public class DataflowsServiceImpl implements DataflowsService {
//    private static final Logger logger = LoggerFactory.getLogger(DataflowsServiceImpl.class);
//
//    @Autowired
//    ActivityLogRepository activityLogRepository;
//
//    @Autowired
//    private DataflowsRepository dataflowsRepository;
//
//    @Autowired
//    private TenantRepository tenantRepository;
//
//    @Override
//    public ResponseEntity<?> insert(DataflowsInsertDto dto, String ip) {
//        int type = 1;
//        String content = "admin insert license";
//        try {
//            logger.info("Insert method License start !");
//            if (dataflowsRepository.existsByName(dto.getName())) {
//                return ResponseEntity.badRequest().body(new MessageResponse(Status.FAIL, "Tên đã tồn tại!", false, true));
//            }
//            DataFlows dataFlows = new DataFlows();
//            dataFlows.setName(dto.getName());
//            dataFlows.setDecscreption(dto.getDescription());
//            dataFlows.setDateCreated(new Date());
//            dataFlows.setDateModified(new Date());
//
//            Tenant tenant = new Tenant();
//            tenant = tenantRepository.findById(TenantContextHolder.getTenantId())
//                    .orElseThrow(() -> new RuntimeException("Tenant not found with ID: " + TenantContextHolder.getTenantId()));
//            dataFlows.setTenant(tenant);
//
//            dataflowsRepository.save(dataFlows);
//
//            logger.info("Apps inserted successfully: {}",dataFlows.getName());
//            ActivityLog activityLogSave = new ActivityLog(type,ip, 67L, "admin", content, new Date(), "POST");
//            activityLogRepository.save(activityLogSave);
//            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "INSERT SUCCESSFULLY"));
//        } catch (Exception e) {
//            logger.error("error" + e.getMessage());
//            ActivityLog activityLogSave = new ActivityLog(0,ip, 67L, "admin", content, new Date(), "POST");
//            activityLogRepository.save(activityLogSave);
//            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error excepted"));
//        }
//    }
//
//    @Override
//    public ResponseEntity<?> update(DataflowsInsertDto dto, Long id, String ip) {
//        String content = "admin apps update";
//        int type = 1;
//        try {
//            logger.info("Update method apps start !");
//            DataFlows dataFlows = dataflowsRepository.findById(id).orElseThrow(() -> new RuntimeException("apps not found"));
//            if (dataflowsRepository.existsByName(dto.getName())) {
//                return ResponseEntity.status(HttpStatus.CONFLICT).body(new MessageResponse(Status.FAIL, "Tên đã tồn tại!", false, true));
//            }
//            dataFlows.setName(dto.getName());
//            dataFlows.setDecscreption(dto.getDescription());
//            dataFlows.setDateModified(new Date());
//            dataFlows.setDateCreated(new Date());
//            dataflowsRepository.save(dataFlows);
//            logger.info("insert success activity log");
//            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "PUT");
//            activityLogRepository.save(activityLogSave);
//            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "UPDATE SUCCESSFULLY"));
//        }catch (RuntimeException e) {
//            logger.error("Error: " + e.getMessage());
//            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "DELETE");
//            activityLogRepository.save(activityLogSave);
//            return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST, new ResponseMess(1, e.getMessage()));
//        } catch (Exception e) {
//            logger.error("error: " + e.getMessage());
//            ActivityLog activityLogSave = new ActivityLog(0,ip, 67L, "admin", content, new Date(), "PUT");
//            activityLogRepository.save(activityLogSave);
//            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50,"Error exception"));
//        }
//    }
//
//    @Override
//    public ResponseEntity<?> delete(Long id, String ip) {
//        String content = "admin Apps deleted !";
//        int type = 1;
//        try {
//            logger.info("Delete method Apps start !");
//            DataFlows dataFlows = dataflowsRepository.findById(id).orElseThrow(() -> new RuntimeException("Apps not found"));
//            dataflowsRepository.delete(dataFlows);
//            logger.info("License deleted successfully with id: {}", id);
//            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "DELETE");
//            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "DELETE SUCCESSFULLY"));
//        }catch (RuntimeException e) {
//            logger.error("Error: " + e.getMessage());
//            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "DELETE");
//            activityLogRepository.save(activityLogSave);
//            return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST, new ResponseMess(1, e.getMessage()));
//        } catch (Exception e) {
//            logger.error("error" + e.getMessage());
//            ActivityLog activityLogSave = new ActivityLog(0,ip, 67L, "admin", content, new Date(), "DELETE");
//            activityLogRepository.save(activityLogSave);
//            return ResponseHelper.getResponseSearchMess(HttpStatus.EXPECTATION_FAILED, new ResponseMess(50, "Error excepted"));
//        }
//    }
//
//    @Override
//    public ResponseEntity<?> getlist(Long id,String name ,String ip, int pageIdx, int pageSize) {
//        int type = 1;
//        String content = "admin get list start";
//        try {
//            List<DataFlows> results = new ArrayList<>();
//            Pageable paging = PageRequest.of(pageIdx, pageSize);
//            Page<DataFlows> dataFlowsPage;
//            if (id == null && name == null ) {
//                dataFlowsPage = dataflowsRepository.findAll(paging);
//                results = dataFlowsPage.getContent();
//                logger.info("All Apps not found");
//                ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
//                activityLogRepository.save(activityLogSave);
//            }else {
//                dataFlowsPage = dataflowsRepository.findDataFlows(id, name != null ? name.trim() : null, TenantContextHolder.getTenantId(), paging);
//                results = dataFlowsPage.getContent();
//                logger.info("Fetching licenses with provided search parameters.");
//            }
//            logger.info("get list jobtitle success page: " + pageIdx + " size: " + pageSize);
//            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "GET");
//            activityLogRepository.save(activityLogSave);
//            return ResponseHelper.getResponses(results,dataFlowsPage.getTotalElements(), dataFlowsPage.getTotalPages(), HttpStatus.OK);
//        } catch (Exception e) {
//            logger.error("error: " + e.getMessage());
//            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
//            activityLogRepository.save(activityLogSave);
//            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
//        }
//    }
//
//}
