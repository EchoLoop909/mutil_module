package bkav.com.springboot.services.impl;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.models.Dto.DeleteDto;
import bkav.com.springboot.models.Dto.ResponseMess;
import bkav.com.springboot.models.Entities.ActivityLog;
import bkav.com.springboot.models.Entities.User;
import bkav.com.springboot.payload.response.MessageResponse;
import bkav.com.springboot.payload.util.*;
import bkav.com.springboot.repository.ActivityLogRepository;
import bkav.com.springboot.repository.UserRepository;
import bkav.com.springboot.services.ActivityLogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.servlet.http.HttpServletRequest;
import java.util.*;

@Service
public class ActivityLogServiceImpl implements ActivityLogService {

    private static final Logger logger = LoggerFactory.getLogger(ActivityLogServiceImpl.class);

    @Autowired
    private ActivityLogRepository activityLogRepository;

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private UserCurrent userCurrent;
    @Autowired
    private ActivityLogService activityLogService;
    @Override
    public ResponseEntity<?> getList(String name, int page, int size, String startTime, String endTime, String ip) {
        try {
//            if (startTime.equalsIgnoreCase("") && endTime.equalsIgnoreCase("") && name.equalsIgnoreCase("")) {
//                return ResponseEntity.ok(new MessageResponse(Status.FAIL, Message.TIME_NOT_NULL, true, false));
//            }
//            User user = userCurrent.getUser();
            List<ActivityLog> activityLogs = new ArrayList<>();
            Pageable paging = PageRequest.of(page, size);
            org.springframework.data.domain.Page<ActivityLog> pageActivityLog;
            if(name == null && startTime == null && endTime ==  null){
                pageActivityLog = activityLogRepository.findAll(paging);
            }else {
                pageActivityLog = activityLogRepository.findActivityLog(paging, name, startTime, endTime);
            }
            activityLogs = pageActivityLog.getContent();
            logger.info("get list activity log success page: " + page + " size: " + size);
//            String type = ActivityType.GET_LIST + Content.activity_log;
//            this.create(user,ip,type,Content.GET_LIST_ACTIVITY_LOG);
            return ResponseHelper.getResponses(activityLogs, pageActivityLog.getTotalElements(), pageActivityLog.getTotalPages(), HttpStatus.OK);
//            return ResponseHelper.getResponse(activityLogs,activityLogs.size(), HttpStatus.OK);
//
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

    @Override
    public ResponseEntity<?> getListLogDaynamic(String name, int page, int size, String startTime, String endTime, String ip) {
        try {
            List<ActivityLog> activityLogs = new ArrayList<>();
            Pageable paging = PageRequest.of(page, size);
            org.springframework.data.domain.Page<ActivityLog> pageActivityLog;
            if(name == null && startTime == null && endTime ==  null){
                pageActivityLog = activityLogRepository.findAllLogDynamic(paging);
            }else {
                pageActivityLog = activityLogRepository.findActivityLogDynamic(paging, name, startTime, endTime);
            }
            activityLogs = pageActivityLog.getContent();
            logger.info("get list activity log success page: " + page + " size: " + size);
            return ResponseHelper.getResponses(activityLogs, pageActivityLog.getTotalElements(), pageActivityLog.getTotalPages(), HttpStatus.OK);
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

    @Override
    public ResponseEntity<?> insert(UserDetails userDetails, String ip, String content) {
        ActivityLog activityLog = new ActivityLog();
        Optional<User> user = userRepository.findByUsername(userDetails.getUsername());
        if (userDetails.getUsername().equalsIgnoreCase("supper_admin")) {
            activityLog.setActivityType(ActivityType.SUPPER_ADMIN);
            activityLog.setContent(Content.SUPPER_ADMIN + " " + content);
        } else {
            activityLog.setActivityType(ActivityType.ADMIN_READ);
            activityLog.setContent(Content.ADMIN + " " + content);
        }
        activityLog.setUsername(userDetails.getUsername());
        activityLog.setIp(ip);
        activityLog.setUserId(user.get().getId());
        activityLogRepository.save(activityLog);
        logger.info("insert success activity log");
        return ResponseEntity.ok(new MessageResponse(Status.SUCCESS, Message.INSERT_SUCCESS, true, false));
    }

    @Override
    public ResponseEntity<?> create(User user, String ip,String type, String content) {
        ActivityLog activityLog = new ActivityLog();
        if (user.getUsername().equalsIgnoreCase("supper_admin")) {
            activityLog.setActivityType(ActivityType.SUPPER_ADMIN);
            activityLog.setContent(Content.SUPPER_ADMIN + " " + content);
        } else {
            activityLog.setActivityType(ActivityType.ADMIN_READ);
            activityLog.setContent(Content.ADMIN + " " + content);
        }
        activityLog.setType(type);
        activityLog.setUsername(user.getUsername());
        activityLog.setIp(ip);
        activityLog.setUserId(user.getId());
        activityLogRepository.save(activityLog);

        logger.info("insert success activity log");
        return ResponseEntity.ok(new MessageResponse(Status.SUCCESS, Message.INSERT_SUCCESS, true, false));
    }


    @Override
    public ResponseEntity<?> delete(DeleteDto deleteDto, String ip) {
        try {
            Long id = deleteDto.getId();
            if (id == null){
                return ResponseEntity.ok(new MessageResponse(Status.EXITS, Message.EXITS, true, false));
            }
            Optional<ActivityLog> activityLog = activityLogRepository.findById(id);
            if (!activityLog.isPresent()){
                return ResponseEntity.ok(new MessageResponse(Status.NOT_EXITS, Message.NOT_EXITS, true, false));
            }
            activityLogRepository.delete(activityLog.get());
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK,new ResponseMess(0,"SUCCESS"));
        }catch (Exception e) {
            logger.error("error: " + e.getMessage());
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }
    //@ApiOperation(value = "", authorizations = {@Authorization(value = "jwtToken")})
    @PostMapping(PathResources.DELETE)
    //@PreAuthorize("hasPermission('ADMIN', 'DELETE')")
    public ResponseEntity<?> delete(@RequestBody DeleteDto deleteDto,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return activityLogService.delete(deleteDto, ip);
    }

}
