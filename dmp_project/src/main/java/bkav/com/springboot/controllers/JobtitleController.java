package bkav.com.springboot.controllers;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.models.Dto.DeleteDto;
import bkav.com.springboot.models.Dto.JobtitleInsertDto;
import bkav.com.springboot.models.Dto.JobtitleUpdateDto;
import bkav.com.springboot.models.Entities.Jobtitles;
import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.services.JobTitleService;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.Authorization;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping(PathResources.JobTitle)

@CrossOrigin(maxAge = 3600)
public class JobtitleController {

    @Autowired
    private JobTitleService jobTitleService;

//    @ApiOperation(value = "", authorizations = {@Authorization(value = "jwtToken")})
    @GetMapping(PathResources.get_list)
//    @PreAuthorize("hasPermission('JOBTITLE', 'READ')")
    public Object getList(@RequestParam(required = false) String JobTitlesName,
                          @RequestParam(required = false) Long id,
                          @RequestParam(defaultValue = "1") int pageIdx,
                          @RequestParam(defaultValue = "100") int pageSize,
                          HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return jobTitleService.get_list(JobTitlesName, id, pageIdx - 1, pageSize, ip);
    }

//    @ApiOperation(value = "", authorizations = {@Authorization(value = "jwtToken")})
    @PostMapping(PathResources.insert_data)
//    @PreAuthorize("hasPermission('JOBTITLE', 'CREATE')")
    public ResponseEntity<?> insert(@RequestBody JobtitleInsertDto jobTitleInserDto,
                                    @RequestParam (defaultValue = "CMS") String channel,
                                    @RequestParam (defaultValue = "l4qf79ck") String transid,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return jobTitleService.insert_data(jobTitleInserDto,ip);
    }

//    @ApiOperation(value = "", authorizations = {@Authorization(value = "jwtToken")})
    @PostMapping(PathResources.DELETE)
//    @PreAuthorize("hasPermission('JOBTITLE', 'DELETE')")
    public ResponseEntity<?> delete(@RequestBody DeleteDto jobtitleDeleteDto,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return jobTitleService.delete(jobtitleDeleteDto, ip);
    }

//    @ApiOperation(value = "", authorizations = {@Authorization(value = "jwtToken")})
    @PostMapping(PathResources.jobtitle_update_data)
//    @PreAuthorize("hasPermission('JOBTITLE', 'UPDATE')")
    public ResponseEntity<?> update(@RequestParam (defaultValue = "CMS") String channel,
                                    @RequestParam (defaultValue = "l4qf79ck") String transid,
                                    @RequestBody JobtitleUpdateDto jobTitleUpdateDto,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return jobTitleService.update(jobTitleUpdateDto,ip);
    }
}
