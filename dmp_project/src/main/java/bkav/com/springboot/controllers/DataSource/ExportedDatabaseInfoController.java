package bkav.com.springboot.controllers.DataSource;

import bkav.com.springboot.models.Dto.DeleteDto;
import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.services.DataSource.ExportedDatabaseInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping(PathResources.EXPORT_DATA_SOURCE)
@CrossOrigin("*")
public class ExportedDatabaseInfoController {

    @Autowired
    private ExportedDatabaseInfoService exportedDatabaseInfoService;

    @GetMapping(PathResources.get_list)
    public Object getList(@RequestParam(required = false) Long dataSourceId,
                          @RequestParam(required = false) String databaseTypeName,
                          @RequestParam(defaultValue = "1") int pageIdx,
                          @RequestParam(defaultValue = "100") int pageSize,
                          HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        if (ip == null) {
            ip = httpServletRequest.getRemoteAddr();
        }
        if ("0:0:0:0:0:0:0:1".equals(ip)) ip = "127.0.0.1";

        return exportedDatabaseInfoService.get_list_exported(
                dataSourceId,
                databaseTypeName,
                pageIdx - 1,
                pageSize,
                ip
        );
    }

    @DeleteMapping(PathResources.DELETE)
    public ResponseEntity<?> delete(@RequestBody DeleteDto deleteDto,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        if (ip == null) {
            ip = httpServletRequest.getRemoteAddr();
        }
        if ("0:0:0:0:0:0:0:1".equals(ip)) ip = "127.0.0.1";

        return exportedDatabaseInfoService.delete(deleteDto, ip);
    }

}
