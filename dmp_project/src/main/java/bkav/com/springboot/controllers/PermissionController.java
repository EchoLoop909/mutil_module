package bkav.com.springboot.controllers;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.models.Dto.*;
import bkav.com.springboot.models.Entities.Permission;
import bkav.com.springboot.models.Entities.RoleGroup;
import bkav.com.springboot.payload.response.MessageResponse;
import bkav.com.springboot.payload.util.Message;
import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.payload.util.PermissionExcelExport;
import bkav.com.springboot.payload.util.Status;
import bkav.com.springboot.repository.PermissionRepository;
import bkav.com.springboot.repository.RoleRepository;
import bkav.com.springboot.services.PermissionService;
import bkav.com.springboot.services.impl.PageServiceImpl;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.Authorization;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@RestController
@RequestMapping(PathResources.PERMISSION)

@CrossOrigin(maxAge = 3600)
public class PermissionController {
    private static final Logger logger = LoggerFactory.getLogger(PageServiceImpl.class);


    @Autowired
    private PermissionService permissionService;

    @Autowired
    private PermissionRepository permissionRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    ModelMapper modelMapper;
    private RolePermissionDto convertToDto(Permission permission) {
        RolePermissionDto rolePermissionDto = modelMapper.map(permission, RolePermissionDto.class);
        return rolePermissionDto;
    }
    //@ApiOperation(value = "", authorizations = {@Authorization(value = "jwtToken")})
    @GetMapping(PathResources.GET_LIST)
    //@PreAuthorize("hasPermission('PERMISSION', 'READ')")
    public Object getList(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long id,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "100") int size,
            HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        logger.info("controller success !");
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";

        return permissionService.getList( name,  id,  page -1,  size,  ip);
    }



    //@ApiOperation(value = "", authorizations = {@Authorization(value = "jwtToken")})
    @PostMapping(PathResources.SAVE)
    //@PreAuthorize("hasPermission('PERMISSION', 'CREATE')")
    public ResponseEntity<?> insert(@Valid @RequestBody PermissionInsertDto permission,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return permissionService.insert(permission, ip);
    }

    //@ApiOperation(value = "", authorizations = {@Authorization(value = "jwtToken")})
    @PutMapping(PathResources.UPDATE)
    //@PreAuthorize("hasPermission('PERMISSION', 'UPDATE')")
    public ResponseEntity<?> update(@Valid @RequestBody PermissionUpdateDto permission,

                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return permissionService.update(permission, ip);
    }

    //@ApiOperation(value = "", authorizations = {@Authorization(value = "jwtToken")})
    @DeleteMapping(PathResources.DELETE)
    //@PreAuthorize("hasPermission('PERMISSION', 'DELETE')")
    public ResponseEntity<?> delete(@RequestBody DeleteDto deleteDto,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return permissionService.delete(deleteDto, ip);
    }

    //@ApiOperation(value = "", authorizations = {@Authorization(value = "jwtToken")})
    @PostMapping(PathResources.INSERT_PERMISSION_EXCEL)
    @CrossOrigin("*")
    //@PreAuthorize("hasPermission('ADMIN', 'READ') or hasPermission('MANAGER', 'READ')")

    public ResponseEntity<?> insertFileExcel(@RequestParam("file") MultipartFile file, HttpServletRequest httpServletRequest) throws Exception {

        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return permissionService.importToDb(file, ip);
    }

    //@ApiOperation(value = "", authorizations = {@Authorization(value = "jwtToken")})
    @PostMapping(PathResources.PERMISSION_TEMPLATE)
    @CrossOrigin("*")
    //@PreAuthorize("hasPermission('ADMIN', 'READ') or hasPermission('MANAGER', 'READ')")
    public ResponseEntity<?> downloadTemplate(HttpServletResponse resp) throws Exception {
        resp.setContentType("application/octet-stream");
        String headerKey = "Content-Disposition";
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy_HH:mm:ss");
        String currentTime = formatter.format(new Date());
        String filename = "Permission" + currentTime + ".xlsx";
        String headerValue = "attachment; filename=" + filename;
        resp.setHeader(headerKey, headerValue);
        List<Permission> permissions = permissionRepository.findAllByDeleteFalse();
        PermissionExcelExport permissionExcelExport = new PermissionExcelExport(permissions);
        permissionExcelExport.export1(resp);
        return new ResponseEntity<>("200", HttpStatus.OK);

    }

    //@ApiOperation(value = "", authorizations = {@Authorization(value = "jwtToken")})
    @GetMapping(value =PathResources.PERMISSION_EXPORT_EXCEL, produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    @CrossOrigin("*")
    //@PreAuthorize("hasPermission('ADMIN', 'READ') or hasPermission('MANAGER', 'READ')")
    public ResponseEntity<?> exportExcel(HttpServletResponse resp) throws Exception {
        resp.setContentType("application/octet-stream");
        String headerKey = "Content-Disposition";
        SimpleDateFormat formatter = new SimpleDateFormat("dd-MM-yyyy_HH:mm:ss");
        String currentTime = formatter.format(new Date());
        String filename = "Permission" + currentTime + ".xlsx";
        String headerValue = "attachment; filename=" + filename;

        resp.setHeader(headerKey, headerValue);
        List<Permission> permissions = permissionRepository.findAllByDeleteFalse();
        PermissionExcelExport permissionExcelExport = new PermissionExcelExport(permissions);
        permissionExcelExport.export(resp);
        return new ResponseEntity<>("200", HttpStatus.OK);
    }



}
