package bkav.com.springboot.controllers;

import bkav.com.springboot.models.Dto.DashbroardsInsertDto;
import bkav.com.springboot.models.Dto.DataflowsInsertDto;
import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.services.DashbroardsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping(PathResources.Dashbroards)
public class DashbroardsController {

    @Autowired
    private DashbroardsService dashbroardsService;

    @PostMapping(PathResources.SAVE)
    public ResponseEntity<?> insert(@RequestBody DashbroardsInsertDto dto,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return dashbroardsService.insert(dto,ip);
    }
    @PostMapping(PathResources.UPDATE)
    public ResponseEntity<?> update(@RequestBody DashbroardsInsertDto dto,
                                    @RequestParam Long id,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return dashbroardsService.update(dto, id, ip);
    }
    @PostMapping(PathResources.DELETE)
    public  ResponseEntity<?> delete(@RequestParam Long id,
                                     HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return dashbroardsService.delete(id,ip);
    }
    @GetMapping(PathResources.GET_LIST)
    public ResponseEntity<?> getList(@RequestParam(required = false) Long id,
                                     @RequestParam(required = false) String name,
                                     @RequestParam(required = false) String status,
                                     @RequestParam(defaultValue = "1") int pageIdx,
                                     @RequestParam(defaultValue = "100") int pageSize,
                                     HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return dashbroardsService.getlist(id,name,status,ip,pageIdx - 1, pageSize);
    }


}
