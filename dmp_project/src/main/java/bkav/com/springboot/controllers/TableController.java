package bkav.com.springboot.controllers;

import bkav.com.springboot.models.Dto.SchemasInsertDto;
import bkav.com.springboot.models.Dto.TableInsertDto;
import bkav.com.springboot.models.Dto.TableUpdateDto;
import bkav.com.springboot.models.Enum.CharacterSet;
import bkav.com.springboot.models.Enum.Collation;
import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.services.TableService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.UUID;

@RestController
@RequestMapping(PathResources.Table)

@CrossOrigin(maxAge = 3600)
public class TableController {

    @Autowired
    private TableService tableService;

    @PostMapping(PathResources.insert_data)
    public ResponseEntity<?> insert(@RequestBody TableInsertDto tableDto,
                                    @RequestParam CharacterSet characterSet,
                                    @RequestParam Collation collation,
                                    @RequestParam (defaultValue = "CMS") String channel,
                                    @RequestParam (defaultValue = "l4qf79ck") String transid,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return tableService.insert_data(tableDto, characterSet, collation, ip);
    }

    @PutMapping(PathResources.UPDATE)
    public ResponseEntity<?> alter(@RequestBody TableUpdateDto tableDto,
                                   @RequestParam CharacterSet characterSet,
                                   @RequestParam Collation collation,
                                   @RequestParam (defaultValue = "CMS") String channel,
                                   @RequestParam (defaultValue = "l4qf79ck") String transid,
                                   HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return tableService.update_data(tableDto, characterSet, collation, ip);
    }

    @DeleteMapping(PathResources.DELETE)
    public ResponseEntity<?> delete(@RequestParam UUID id,
                                    @RequestParam (defaultValue = "CMS") String channel,
                                    @RequestParam (defaultValue = "l4qf79ck") String transid,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return tableService.delete_data(id, ip);
    }

}
