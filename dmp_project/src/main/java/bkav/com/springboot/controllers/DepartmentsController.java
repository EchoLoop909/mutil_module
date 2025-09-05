package bkav.com.springboot.controllers;


import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.models.Dto.*;
import bkav.com.springboot.models.Entities.Departments;
import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.repository.DepartsmentRepository;
import bkav.com.springboot.services.DepartmentsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping(PathResources.Department)

@CrossOrigin("*")
public class DepartmentsController {

    @Autowired
    private DepartmentsService departmentsService;
    @Autowired
    private DepartsmentRepository departsmentRepository;

    @GetMapping(PathResources.getdept)
    public Object getList(@RequestParam(defaultValue = "1") int pageIdx,
                          @RequestParam(defaultValue = "100") int pageSize,
                          @RequestParam(required = false) String name,
                          @RequestParam(required = false) String unit,
                          @RequestParam(required = false ,defaultValue = "true") Boolean status ,
                          HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return departmentsService.getList(name, status, unit, pageIdx - 1, pageSize, ip);
    }

    @GetMapping(PathResources.get_list_by_userid)
    public Object getListByUserId(@RequestParam(defaultValue = "1") int pageIdx,
                                  @RequestParam(defaultValue = "100") int pageSize,
                                  @RequestParam(required = true) Long userId,
                                  HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return departmentsService.getListByUserId(userId, pageIdx - 1, pageSize, ip);
    }

    @PostMapping(PathResources.insert_data)
    public ResponseEntity<?> insert(@RequestBody DeptInsertDto departments,
                                    @RequestParam(defaultValue = "CMS") String channel,
                                    @RequestParam(defaultValue = "l4qf79ck") String transid,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return departmentsService.insert(departments, ip);
    }

    @PostMapping(PathResources.insertUser)
    public ResponseEntity<?> insertUser(@RequestBody DeptUserInsertDto dto,
                                        @RequestParam(defaultValue = "CMS") String channel,
                                        @RequestParam(defaultValue = "l4qf79ck") String transid,
                                        HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return departmentsService.insertUser(dto, ip);
    }
    @PutMapping(PathResources.update_user_in_department)
    public ResponseEntity<?> updateUserInDept(@RequestParam(defaultValue = "CMS") String channel,
                                              @RequestParam(defaultValue = "l4qf79ck") String transid,
                                              @RequestBody UserInDeptUpdateDto dto,
                                              HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return departmentsService.updateUserInDept(dto, ip);
    }

    @DeleteMapping(PathResources.DELETE_USER_IN_DEPT)
    public ResponseEntity<?> deleteUserInDept(@RequestBody UserInDeptDto dto,
                                              HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return departmentsService.deleteUserInDept(dto, ip);
    }

    @PutMapping(PathResources.update_data)
    public ResponseEntity<?> update(@RequestParam(defaultValue = "CMS") String channel,
                                    @RequestParam(defaultValue = "l4qf79ck") String transid,
                                    @RequestBody DeptUpdateDto departments,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return departmentsService.update(departments, ip);
    }

    @DeleteMapping(PathResources.DELETE_DEPART)
    public ResponseEntity<?> delete(@RequestBody DeleteDto deleteDto,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return departmentsService.delete(deleteDto, ip);
    }




    @GetMapping("/by-tenant")
    public ResponseEntity<?> getDepartmentsByTenantPaged(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        try {
            Pageable pageable = PageRequest.of(page - 1, size);
            Page<Departments> departments = departmentsService.getDepartmentsByTenantId( pageable);

            if (departments.isEmpty()) {
                return ResponseEntity.noContent().build();
            }
            List<Departments> departmentsList = departments.getContent();

            return ResponseHelper.getResponses(
                    departmentsList,
                    departments.getTotalElements(),
                    departments.getTotalPages(),
                    HttpStatus.OK
            );

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Lỗi khi truy vấn phòng ban theo tenant: " + e.getMessage());
        }
    }

    @GetMapping("/")
    public ResponseEntity<?> getall(){
        List<Departments> list = departsmentRepository.findAll();
        return ResponseHelper.buildResponse(list, HttpStatus.OK);
    }

}
