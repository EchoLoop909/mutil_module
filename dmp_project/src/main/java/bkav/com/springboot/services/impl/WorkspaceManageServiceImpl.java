package bkav.com.springboot.services.impl;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.models.Dto.ResponseMess;
import bkav.com.springboot.models.Entities.ActivityLog;
import bkav.com.springboot.models.Entities.Apps;
import bkav.com.springboot.models.Entities.Workspace;
import bkav.com.springboot.models.Entities.WorkspaceManage;
import bkav.com.springboot.repository.ActivityLogRepository;
import bkav.com.springboot.repository.TenantRepository;
import bkav.com.springboot.repository.WorkspaceManageRespository;
import bkav.com.springboot.repository.WorkspaceRespository;
import bkav.com.springboot.services.ActivityLogService;
import bkav.com.springboot.services.WorkspaceManageService;
import bkav.com.springboot.tenant.TenantContextHolder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import scala.App;

@Service
public class WorkspaceManageServiceImpl implements WorkspaceManageService {
    private static final Logger logger = LoggerFactory.getLogger(WorkspaceServiceImpl.class);

    @Autowired
    ActivityLogRepository activityLogRepository;

    @Autowired
    private TenantRepository tenantRepository;

    @Autowired
    private WorkspaceManageRespository workspaceManageRespository;

    @Autowired
    private WorkspaceRespository workspaceRespository;
//    @Override
//    public ResponseEntity<?> getlist(Long id, String keyword,String ip, int i, int pageSize) {
//        String content = "admin get list workspace manage";
//        try {
//            Optional<WorkspaceManage> workspaceManageOpt = workspaceManageRespository.findById(id);
//            if (!workspaceManageOpt.isPresent()) {
//                return ResponseHelper.getResponseSearchMess(HttpStatus.NOT_FOUND,
//                        new ResponseMess(50, "Workspace manage not found"));
//            }
//            WorkspaceManage workspaceManage = workspaceManageOpt.get();
//
//            String keywordLower = keyword.toLowerCase();
//
//            // Lọc từng danh sách
//            workspaceManage.setApps(
//                    workspaceManage.getApps().stream()
//                            .filter(a -> a.getName().toLowerCase().contains(keywordLower)
//                                    || (a.getDecscreption() != null && a.getDecscreption().toLowerCase().contains(keywordLower)))
//                            .collect(Collectors.toList())
//            );
//
//            workspaceManage.setDashbroards(
//                    workspaceManage.getDashbroards().stream()
//                            .filter(d -> d.getName().toLowerCase().contains(keywordLower)
//                                    || (d.getDescription() != null && d.getDescription().toLowerCase().contains(keywordLower))
//                                    || (d.getStatus() != null && d.getStatus().toLowerCase().contains(keywordLower)))
//                            .collect(Collectors.toList())
//            );
//
//            workspaceManage.setDataFlows(
//                    workspaceManage.getDataFlows().stream()
//                            .filter(df -> df.getName().toLowerCase().contains(keywordLower)
//                                    || (df.getDecscreption() != null && df.getDecscreption().toLowerCase().contains(keywordLower)))
//                            .collect(Collectors.toList())
//            );
//
//            workspaceManage.setDatapipelines(
//                    workspaceManage.getDatapipelines().stream()
//                            .filter(dp -> dp.getName().toLowerCase().contains(keywordLower)
//                                    || (dp.getDecscreption() != null && dp.getDecscreption().toLowerCase().contains(keywordLower)))
//                            .collect(Collectors.toList())
//            );
//
//            workspaceManage.setDatawarehouses(
//                    workspaceManage.getDatawarehouses().stream()
//                            .filter(dw -> dw.getName().toLowerCase().contains(keywordLower)
//                                    || (dw.getDecscreption() != null && dw.getDecscreption().toLowerCase().contains(keywordLower)))
//                            .collect(Collectors.toList())
//            );
//
//            workspaceManage.setDataSourceIntes(
//                    workspaceManage.getDataSourceIntes().stream()
//                            .filter(ds -> ds.getName().toLowerCase().contains(keywordLower))
//                            .collect(Collectors.toList())
//            );
//
//            return ResponseEntity.ok(workspaceManage);
//
//        } catch (Exception e) {
//            logger.error("error " + e.getMessage(), e);
//            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "DELETE");
//            activityLogRepository.save(activityLogSave);
//            return ResponseHelper.getResponseSearchMess(HttpStatus.EXPECTATION_FAILED,
//                    new ResponseMess(50, "Error excepted"));
//        }
//    }
//
//

//    @Override
//    public ResponseEntity<?> getlist(Long id, String keyword, String ip, int page, int pageSize) {
//        String content = "admin get list workspace manage";
//        try {
//            String keywordLower = Optional.ofNullable(keyword).orElse("").toLowerCase();
//
//            if (id != null) {
//                // Lọc theo ID
//                Optional<WorkspaceManage> workspaceManageOpt = workspaceManageRespository.findById(id);
//                if (!workspaceManageOpt.isPresent()) {
//                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
//                            .body(new ResponseMess(404, "WorkspaceManage not found"));
//                }
//
//                ResponseEntity<Object> workspaceManage = filterWorkspace(workspaceManageOpt.get(), keywordLower);
//                return ResponseEntity.ok(workspaceManage);
//            } else {
//                // Không có ID -> trả về danh sách phân trang
//                Page<WorkspaceManage> result = workspaceManageRespository.findAll(
//                        PageRequest.of(page, pageSize)
//                );
//
//                List<ResponseEntity<Object>> filteredList = result.getContent().stream()
//                        .map(ws -> filterWorkspace(ws, keywordLower))
//                        .collect(Collectors.toList());
//
//                return ResponseEntity.ok(filteredList);
//            }
//        } catch (Exception e) {
//            logger.error("Error in getlist: {}", e.getMessage(), e);
//            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "DELETE");
//            activityLogRepository.save(activityLogSave);
//            return ResponseHelper.getResponseSearchMess(
//                    HttpStatus.EXPECTATION_FAILED,
//                    new ResponseMess(50, "Error occurred")
//            );
//        }
//    }

//    private ResponseEntity<Object> filterWorkspace(WorkspaceManage wm, String keywordLower) {
//        final String kw = keywordLower == null ? "" : keywordLower;
//
//        // Apps
//        wm.setAppLinks(
//                defaultSet(wm.getAppLinks())
//                        .stream()
//                        .filter(a -> containsIgnoreCase(a.(), kw)
//                                || containsIgnoreCase(a.getDecscreption(), kw))
//                        .collect(Collectors.toCollection(HashSet::new))
//        );
//
//        // Dashboards
//        wm.setDashbroards(
//                defaultSet(wm.getDashbroards())
//                        .stream()
//                        .filter(d -> containsIgnoreCase(d.getName(), kw)
//                                || containsIgnoreCase(d.getDescription(), kw)
//                                || containsIgnoreCase(d.getStatus(), kw))
//                        .collect(Collectors.toCollection(HashSet::new))
//        );
//
//        // DataFactories
//        wm.setDataFactories(
//                defaultSet(wm.getDataFactories())
//                        .stream()
//                        .filter(df -> containsIgnoreCase(df.getName(), kw)
//                                || containsIgnoreCase(df.getDescription(), kw))
//                        .collect(Collectors.toCollection(HashSet::new))
//        );
//
//        // Datawarehouses
//        wm.setDatawarehouses(
//                defaultSet(wm.getDatawarehouses())
//                        .stream()
//                        .filter(dw -> containsIgnoreCase(dw.getName(), kw)
//                                || containsIgnoreCase(dw.getDecscreption(), kw)) // nếu entity dùng description khác, đổi lại cho đúng
//                        .collect(Collectors.toCollection(HashSet::new))
//        );
//
//        // DataSourceIntes
////        wm.setDataSourceIntes(
////                defaultSet(wm.getDataSourceIntes())
////                        .stream()
////                        .filter(ds -> containsIgnoreCase(ds.getName(), kw))
////                        .collect(Collectors.toCollection(HashSet::new))
////        );
//
//        return ResponseHelper.buildResponse(wm, HttpStatus.OK);
//    }

    private <T> Set<T> defaultSet(Set<T> s) {
        return s == null ? Collections.emptySet() : s;
    }

    private boolean containsIgnoreCase(String s, String kwLower) {
        return s != null && kwLower != null && s.toLowerCase().contains(kwLower);
    }
}