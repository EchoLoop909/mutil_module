package bkav.com.springboot.controllers;

import bkav.com.springboot.models.Dto.*;
import bkav.com.springboot.models.Enum.FactoryType;
import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.services.QueryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping(PathResources.QUERY)
public class QueryController {

    @Autowired
    private QueryService queryService;

    @PostMapping("/execute")
    public ResponseEntity<?> executeQuery(
            @RequestBody QueryDto query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return queryService.excuteQuery(query.getQuery(), query.getSchemaId(), page, size, ip);
    }

    @PostMapping(PathResources.SAVE)
    public ResponseEntity<?> insert(@RequestBody QueryInsertDto queryInsertDto,
                                    @RequestParam (defaultValue = "CMS") String channel,
                                    @RequestParam (defaultValue = "l4qf79ck") String transid,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return queryService.save(queryInsertDto,ip);
    }

    @GetMapping(PathResources.get_list)
    public ResponseEntity<?> getList(@RequestParam(required = true) String schemaId,
                                     @RequestParam(required = false) String id,
                                     HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return queryService.getList(schemaId, id, ip);
    }

    @PostMapping(PathResources.DELETE)
    public ResponseEntity<?> delete(@RequestBody DeleteDtoV2 deleteDto,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return queryService.delete(deleteDto, ip);
    }

}
