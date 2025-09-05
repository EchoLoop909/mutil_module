package bkav.com.springboot.controllers;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.models.Dto.*;
import bkav.com.springboot.models.Entities.RoleGroup;
import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.services.RoleService;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.Authorization;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping(PathResources.ROLE)

@CrossOrigin(maxAge = 3600)
public class RoleController {

    @Autowired
    private RoleService roleService;

    //    //@ApiOperation(value = "", authorizations = {@Authorization(value = "jwtToken")})
    @GetMapping(PathResources.GET_LIST)
//    //@PreAuthorize("hasPermission('ROLE', 'READ')")
    public ResponseEntity<?> getList(@RequestParam(required = false) String name,
                                     @RequestParam(required = false) Long id,
                                     @RequestParam(defaultValue = "1") int page,
                                     @RequestParam(defaultValue = "100") int size,
                                     HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1"))  ip = "127.0.0.1";
        return roleService.getList(name, id, (page - 1), size, ip);
    }

    //@ApiOperation(value = "", authorizations = {@Authorization(value = "jwtToken")})
    @GetMapping(PathResources.GetRolePermission)
    //@PreAuthorize("hasPermission('ROLE', 'READ')")
//    //@PreAuthorize("hasPermission('ADMIN', 'READ') or hasPermission('MANAGER', 'READ')")
    public ResponseEntity<?> getListPermissionRole(@RequestParam(required = false) Long role_id,
                                                   @RequestParam(defaultValue = "1") int page,
                                                   @RequestParam(defaultValue = "100") int size,
                                                   HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return roleService.getListPermisionRole(role_id, (page - 1), size, ip);
    }

    //@ApiOperation(value = "", authorizations = {@Authorization(value = "jwtToken")})
    @PostMapping(PathResources.SAVE)
//    //@PreAuthorize("hasPermission('ROLE', 'CREATE')")
//    @PreAuthorize("hasPermission('ADMIN', 'READ') or hasPermission('MANAGER', 'READ')")
    public ResponseEntity<?> insertRole(@Valid @RequestBody RoleGroupPagePermissionInsertDto role,
                                        HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return roleService.insert(role, ip);
    }

    //@ApiOperation(value = "", authorizations = {@Authorization(value = "jwtToken")})
    @PostMapping(PathResources.UPDATE)
    //@PreAuthorize("hasPermission('ROLE', 'UPDATE')")
    public ResponseEntity<?> updateRole(@Valid @RequestBody RoleGroupPagePermissionUpdateDto role,
                                        HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return roleService.update(role,  ip);
    }

    //@ApiOperation(value = "", authorizations = {@Authorization(value = "jwtToken")})
    @PostMapping(PathResources.DELETE)
    //@PreAuthorize("hasPermission('ROLE', 'DELETE')")
    public ResponseEntity<?> delete(@RequestBody DeleteDto deleteDto,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return roleService.delete(deleteDto, ip);
    }

//    //@ApiOperation(value = "", authorizations = {@Authorization(value = "jwtToken")})
//    @GetMapping(PathResources.GetRolePage)
//    //@PreAuthorize("hasPermission('ROLE', 'READ')")
//    public Object getListP(@RequestParam(required = false) Long id,
//                           @RequestParam(defaultValue = "1") int page,
//                           @RequestParam(defaultValue = "100") int size,
//                           HttpServletRequest httpServletRequest) {
//        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
//        ip = httpServletRequest.getRemoteAddr();
//        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
//        return roleService.findAllPage(id,page, size,ip);
//    }

    @GetMapping(PathResources.Get_AllRoleByTenant)
    //@PreAuthorize("hasPermission('ROLE', 'READ')")
    public Object getListByTenant(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "100") int size,
            HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        Page<RoleGroup> roleGroups = (Page<RoleGroup>) roleService.findAllRoleByTenant(page, size, ip);

        if (roleGroups.isEmpty()) {
            return ResponseEntity.noContent().build();
        }

        List<RoleGroupDTO> dtoList = convertToDTO(roleGroups.getContent());

        return ResponseHelper.getResponses(dtoList, roleGroups.getTotalElements(), roleGroups.getTotalPages(), HttpStatus.OK);
    }

    public List<RoleGroupDTO> convertToDTO(List<RoleGroup> roleGroups) {
        return roleGroups.stream().map(role -> {
            RoleGroupDTO dto = new RoleGroupDTO();
            dto.setId(role.getId());
            dto.setName(role.getName());
            dto.setDescription(role.getDescription());
            dto.setStatus(role.isStatus());
            dto.setDelete(role.isDelete());
            dto.setTenantId(role.getTenant() != null ? role.getTenant().getTenantId() : null);
            return dto;
        }).collect(Collectors.toList());
    }

}
