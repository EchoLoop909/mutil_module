package bkav.com.springboot.controllers;

import bkav.com.springboot.models.Dto.DataFieldInsertDto;
import bkav.com.springboot.models.Dto.DataFieldUpdateDto;
import bkav.com.springboot.models.Dto.TableInsertDto;
import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.services.FieldService;
import bkav.com.springboot.services.TableService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping(PathResources.Field)

@CrossOrigin(maxAge = 3600)
public class FieldController {

    @Autowired
    private TableService tableService;

    @Autowired
    private FieldService fieldService;


    @PostMapping(PathResources.insert_data)
    public ResponseEntity<?> insert(@RequestBody DataFieldInsertDto dto,
                                    @RequestParam (defaultValue = "CMS") String channel,
                                    @RequestParam (defaultValue = "l4qf79ck") String transid,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return fieldService.insert_dataField(dto,ip);
    }

    @PutMapping(PathResources.update)
    public ResponseEntity<?> update(@RequestBody DataFieldUpdateDto dataFieldUpdateDto,
                                    @RequestParam (defaultValue = "CMS") String channel,
                                    @RequestParam (defaultValue = "l4qf79ck") String transid,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return fieldService.update_dataField(dataFieldUpdateDto, ip);
    }

    @DeleteMapping(PathResources.DELETE)
    public ResponseEntity<?> delete(@RequestParam String dataFieldId,
                                    @RequestParam (defaultValue = "CMS") String channel,
                                    @RequestParam (defaultValue = "l4qf79ck") String transid,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return fieldService.delete_dataField(dataFieldId, ip);
    }

}
