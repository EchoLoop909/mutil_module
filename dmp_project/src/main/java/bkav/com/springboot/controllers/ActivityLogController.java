package bkav.com.springboot.controllers;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.models.Dto.DeleteDto;
import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.repository.ActivityLogRepository;
import bkav.com.springboot.services.ActivityLogService;
import com.example.multimodule.service.MyService;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.Authorization;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Date;

@RestController
@CrossOrigin(maxAge = 3600)
@RequestMapping(PathResources.ACTIVITY_LOG)
public class ActivityLogController {

    @Autowired
    private ActivityLogService activityLogService;
    @Autowired
    private ActivityLogRepository activityLogRepository;

    //@ApiOperation(value = "", authorizations = {@Authorization(value = "jwtToken")})
    @GetMapping(PathResources.GET_LIST)
    @PreAuthorize("hasPermission('ACTIVITYLOG', 'READ')")
    public ResponseEntity<?> getList(@RequestParam(required = false) String name,
                                     @RequestParam(defaultValue = "1") int page,
                                     @RequestParam(defaultValue = "100") int size,
                                     @RequestParam(required = false) String start_time,
                                     @RequestParam(required = false) String end_time,
                                     HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
//        return activityLogService.getList(name, (page - 1), size, start_time, end_time, ip);
        return activityLogService.getList(name, page-1, size, start_time, end_time, ip);
    }
    //@ApiOperation(value = "", authorizations = {@Authorization(value = "jwtToken")})
    @PostMapping(PathResources.DELETE)
    //@PreAuthorize("hasPermission('ACTIVITYLOG', 'DELETE')")
    public ResponseEntity<?> delete(@RequestBody DeleteDto deleteDto,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return activityLogService.delete(deleteDto, ip);
    }

    @GetMapping(PathResources.GET_LIST_LOG_DYNAMIC)
    //@PreAuthorize("hasPermission('ACTIVITYLOG', 'READ')")
    public ResponseEntity<?> getListLogDynamic(@RequestParam(required = false) String name,
                                     @RequestParam(defaultValue = "1") int page,
                                     @RequestParam(defaultValue = "100") int size,
                                     @RequestParam(required = false) String start_time,
                                     @RequestParam(required = false) String end_time,
                                     HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
//        return activityLogService.getList(name, (page - 1), size, start_time, end_time, ip);
        return activityLogService.getListLogDaynamic(name, page-1, size, start_time, end_time, ip);
    }


    private final MyService myService;

    public ActivityLogController(MyService myService) {
        this.myService = myService;
    }

    @GetMapping("/")
    public String home() {
        return myService.message();
    }
}
