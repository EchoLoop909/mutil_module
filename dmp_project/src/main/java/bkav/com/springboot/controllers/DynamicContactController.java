package bkav.com.springboot.controllers;

import bkav.com.springboot.models.Dto.DynamicDto.*;
import bkav.com.springboot.payload.util.Dynamic.DateUtils;
import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.services.DynamicContactService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.io.IOException;
import java.util.Date;

@RestController
@RequestMapping(PathResources.DYNAMIC_CONTACT)
@CrossOrigin(maxAge = 3600)

public class DynamicContactController {

    @Autowired
    private DynamicContactService dynamicContactService;

    private static final Logger logger = LoggerFactory.getLogger(DynamicContactController.class);

    @GetMapping(PathResources.GET_LIST)
//    @ApiOperation(value = "", authorizations = {@Authorization(value = "jwtToken")})
//    @PreAuthorize("hasPermission('ADMIN', 'READ') or hasPermission('MANAGER', 'READ')")
    public ResponseEntity<?> getList(@RequestParam(defaultValue = "1") int page,
                                     @RequestParam(defaultValue = "10") int size,
                                     @RequestParam(required = false) String name,
                                     @RequestParam(required = false) String domain,
                                     @RequestParam(required = false) String domain_new,
                                     @RequestParam(required = false) Boolean agency,
                                     HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return dynamicContactService.getList((page - 1), size, name, domain, domain_new, agency, ip);
    }

    @GetMapping(PathResources.GET_LIST_BY_ACTIVE)
    @CrossOrigin("*")
    public ResponseEntity<?> getListByActive(@RequestParam(defaultValue = "1") int page,
                                     @RequestParam(defaultValue = "10") int size,
                                     @RequestParam(required = false) Long active,
                                     @RequestParam(required = false) String domain,
                                             @RequestParam(required = false) Boolean agency,
                                     HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        logger.info("DynamicContactController/GET_LIST_BY_ACTIVE Successfully");
        return dynamicContactService.getListByActive((page - 1), size, active, domain, agency, ip);
    }

    @GetMapping(PathResources.GET_LIST_BY_ACTIVE_NOT_APPROVED)
    @CrossOrigin("*")
    public ResponseEntity<?> getListByActiveNotApproved(@RequestParam(defaultValue = "1") int page,
                                             @RequestParam(defaultValue = "10") int size,
                                             @RequestParam(required = false) String domain,
                                             HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        logger.info("DynamicContactController/GET_LIST_BY_ACTIVE_NOT_APPROVED Successfully");
        return dynamicContactService.getListByActiveNotApproved((page - 1), size, domain, ip);
    }

    @PutMapping(PathResources.UPDATE_ACTIVE)
    public ResponseEntity<?> updateActive(@RequestBody DynamicUpdateActiveDto dto,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        logger.info("DynamicContactController/UPDATE_ACTIVE Successfully");
        return dynamicContactService.updateActive(dto, ip);
    }

    @PostMapping(PathResources.CREATE)
    public ResponseEntity<?> insert(@Valid @RequestBody DynamicContactInsertDto dto,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        logger.info("DynamicContactController/CREATE Successfully");
        return dynamicContactService.insert(dto, ip);
    }

    @PostMapping(PathResources.CREATE_TOKEN)
    public ResponseEntity<?> createToken(@RequestBody IdDto dto,
                                         HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        logger.info("DynamicContactController/CREATE_TOKEN Successfully");
        return dynamicContactService.createToken(dto, ip);
    }

    @PostMapping(PathResources.EXPORT_EXCEL)
    public void exportOrganToExcel(HttpServletResponse response) throws IOException {
        response.setContentType("application/octet-stream");
        String headerKey = "Content-Disposition";
        String currentDate = DateUtils.format(new Date(), DateUtils.VN_DATE_FORMAT_D);
        String headerValue = "attachment; filename=To_chuc-" + currentDate + ".xlsx";
        response.setHeader(headerKey, headerValue);
        dynamicContactService.exportExcel(response);
    }

    @PostMapping(PathResources.TEMPLATE_EXCEL)
    public void templateExcel(HttpServletResponse response) throws IOException {
        response.setContentType("application/octet-stream");
        String headerKey = "Content-Disposition";
        String currentDate = DateUtils.format(new Date(), DateUtils.VN_DATE_FORMAT_D);
        String headerValue = "attachment; filename=To_chuc-" + currentDate + ".xlsx";
        response.setHeader(headerKey, headerValue);
        dynamicContactService.templateExcel(response);
    }


    @GetMapping(PathResources.GET_CHARTDATA)
    public ChartDataDto getChartData(){
        return  dynamicContactService.getChartData();
    }

    @PutMapping("/update")
    public ResponseEntity<?> updateDynamicContact(@RequestBody DynamicContactUpdateDto dto,
                                                  HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = (ip != null && ip.length() > 0) ? ip : httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) {
            ip = "127.0.0.1";
        }
        return dynamicContactService.update(dto, ip);
    }

    @DeleteMapping(PathResources.DELETE)
    public ResponseEntity<?> delete(@RequestParam Long id,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return dynamicContactService.delete(id, ip);
    }

    @PostMapping(PathResources.INSERT_PERMISSION_EXCEL)
    public ResponseEntity<?> insertFileExcel(@RequestParam("file") MultipartFile file, HttpServletRequest httpServletRequest) throws Exception {

        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return dynamicContactService.imExcelport(file, ip);
    }

    @PostMapping(PathResources.REJECT)
    //thu hoi
    public ResponseEntity<?> reject(@RequestBody IdDto dto,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return dynamicContactService.reject(dto, ip);
    }

    @GetMapping(PathResources.CANCEL)
    // tu choi
    public ResponseEntity<?> getListCancel(@RequestParam(defaultValue = "1") int page,
                                           @RequestParam(defaultValue = "10") int size,
                                           @RequestParam(required = false) String domain,
                                           @RequestParam(required = false) String name,
                                           HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return dynamicContactService.getListCancel((page - 1), size, domain, name, ip);
    }

}
