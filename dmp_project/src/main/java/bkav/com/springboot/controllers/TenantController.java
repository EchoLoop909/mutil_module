package bkav.com.springboot.controllers;

import bkav.com.springboot.models.Dto.TenantIDRequestDto;
import bkav.com.springboot.models.Dto.TenantRequestDto;
import bkav.com.springboot.models.Entities.Tenant;
import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.services.TenantService;
import org.springframework.http.HttpRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping(PathResources.TENANT)
public class TenantController {

    private final TenantService service;

    public TenantController(TenantService service) {
        this.service = service;
    }



    @GetMapping
    public Object getall(@RequestParam(required = false) String name,
                         @RequestParam(required = false) Boolean isActive,
                         @RequestParam(defaultValue = "1") int pageIdx,
                         @RequestParam(defaultValue = "10") int pageSize,
                         HttpServletRequest request) {
        String ip = request.getHeader("X-FORWARDED-FOR");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        return service.getAll(name, isActive, pageIdx - 1, pageSize, ip);
    }




    @PostMapping
    public ResponseEntity<?> insert(@RequestBody TenantRequestDto tenantRequestDto,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = (ip == null || ip.isEmpty()) ? httpServletRequest.getRemoteAddr() : ip;
        if ("0:0:0:0:0:0:0:1".equals(ip)) ip = "127.0.0.1";

        return service.insert(tenantRequestDto, ip);
    }


    @DeleteMapping
    public ResponseEntity<?> delete(@RequestParam String tenantId,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return service.delete( tenantId,ip);
    }

    @PostMapping("/update")
    public ResponseEntity<?> update(@RequestBody TenantIDRequestDto dto,
                                    HttpServletRequest request) {
        String ip = request.getHeader("X-FORWARDED-FOR");
        ip = (ip == null || ip.isEmpty()) ? request.getRemoteAddr() : ip;
        if ("0:0:0:0:0:0:0:1".equals(ip)) ip = "127.0.0.1";

        return service.update(dto, ip);
    }

}
