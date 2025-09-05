package bkav.com.springboot.controllers;

import bkav.com.springboot.models.Dto.DataflowsInsertDto;
import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.services.DatawarehouseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping(PathResources.Datawarehouse)

public class DatawarehouseController {
    @Autowired
    DatawarehouseService datawarehouseService;

    @PostMapping(PathResources.SAVE)
    public ResponseEntity<?> insert(@RequestBody DataflowsInsertDto dto,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return datawarehouseService.insert(dto,ip);
    }
    @PostMapping(PathResources.UPDATE)
    public ResponseEntity<?> update(@RequestBody DataflowsInsertDto dto,
                                    @RequestParam Long id,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return datawarehouseService.update(dto, id, ip);
    }
    @PostMapping(PathResources.DELETE)
    public  ResponseEntity<?> delete(@RequestParam Long id,
                                     HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return datawarehouseService.delete(id,ip);
    }
    @GetMapping(PathResources.GET_LIST)
    public ResponseEntity<?> getList(@RequestParam(required = false) Long id,
                                     @RequestParam(required = false) String name,
                                     @RequestParam(defaultValue = "1") int pageIdx,
                                     @RequestParam(defaultValue = "100") int pageSize,
                                     HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return datawarehouseService.getlist(id,name,ip,pageIdx - 1, pageSize);
    }

}
