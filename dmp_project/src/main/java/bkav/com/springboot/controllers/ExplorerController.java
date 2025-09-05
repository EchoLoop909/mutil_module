package bkav.com.springboot.controllers;

import bkav.com.springboot.models.Dto.ExplorerCreateDTO;
import bkav.com.springboot.models.Dto.ExplorerDto;
import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.services.ExplorerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping(PathResources.EXPLORER)
public class ExplorerController {

    @Autowired
    private ExplorerService explorerService;

    @GetMapping(PathResources.GET_LIST)
    public ResponseEntity<?> getlist(@RequestParam(required = false) Long id,
                                     @RequestParam(defaultValue = "1") int page,
                                     @RequestParam(defaultValue = "100") int size,
                                     HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1"))  ip = "127.0.0.1";
        return explorerService.getList(id,ip,(page - 1),size);
    }

    @PostMapping(PathResources.CREATE)
    public ResponseEntity<?> insert(@RequestBody ExplorerCreateDTO dto,
                                    HttpServletRequest request) {
        String ip = getClientIp(request);
        return explorerService.insert(dto, ip);
    }

    @PutMapping(PathResources.UPDATE)
    public ResponseEntity<?> update(@RequestParam Long id,
                                    @RequestBody ExplorerDto dto,
                                    HttpServletRequest request) {
        String ip = getClientIp(request);
        return explorerService.update(id, dto, ip);
    }

    @DeleteMapping(PathResources.DELETE)
    public ResponseEntity<?> delete(@RequestParam Long id,
                                    HttpServletRequest request) {
        String ip = getClientIp(request);
        return explorerService.delete(id, ip);
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-FORWARDED-FOR");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        if ("0:0:0:0:0:0:0:1".equals(ip)) {
            ip = "127.0.0.1";
        }
        return ip;
    }

}
