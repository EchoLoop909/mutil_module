package bkav.com.springboot.controllers;

import bkav.com.springboot.models.Dto.DeleteDto;
import bkav.com.springboot.models.Dto.PositionInsertDto;
import bkav.com.springboot.models.Dto.PositionUpdateDto;
import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.services.PositionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping(PathResources.Position)

@CrossOrigin(maxAge = 3600)
public class PositionController {

    @Autowired
    private PositionService positionService;

    @GetMapping(PathResources.get_list)
    public Object getList(@RequestParam(required = false) String name,
                          @RequestParam(required = false) Long id,
                          @RequestParam(defaultValue = "1") int pageIdx,
                          @RequestParam(defaultValue = "100") int pageSize,
                          HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return positionService.get_list(name, id, pageIdx - 1, pageSize, ip);
    }

    @PostMapping(PathResources.insert_data)
    public ResponseEntity<?> insert(@RequestBody PositionInsertDto positionInsertDto,
                                    @RequestParam(defaultValue = "CMS") String channel,
                                    @RequestParam(defaultValue = "l4qf79ck") String transid,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return positionService.insert_data(positionInsertDto, ip);
    }

    @DeleteMapping(PathResources.DELETE)
    public ResponseEntity<?> delete(@RequestBody DeleteDto deleteDto,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return positionService.delete(deleteDto, ip);
    }

    @PutMapping(PathResources.position_update_data)
    public ResponseEntity<?> update(@RequestParam(defaultValue = "CMS") String channel,
                                    @RequestParam(defaultValue = "l4qf79ck") String transid,
                                    @RequestBody PositionUpdateDto position,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return positionService.update(position, ip);
    }
}
