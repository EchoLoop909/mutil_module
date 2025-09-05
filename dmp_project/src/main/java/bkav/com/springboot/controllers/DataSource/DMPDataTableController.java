package bkav.com.springboot.controllers.DataSource;

import bkav.com.springboot.models.Dto.DataSourceDto.DataTableSyncDto;
import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.services.DataSource.DMPDataTableService;
import bkav.com.springboot.services.DataSource.DMPDataTableService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping(PathResources.DATA_TABLE_DMP)
@CrossOrigin(maxAge = 3600)
public class DMPDataTableController {

    @Autowired
    private DMPDataTableService dataTableService;

    private static final Logger logger = LoggerFactory.getLogger(DMPDataTableController.class);

    @GetMapping(PathResources.get_list)
    public Object getList(@RequestParam(required = false) Long id,
                          @RequestParam(defaultValue = "1") int pageIdx,
                          @RequestParam(defaultValue = "100") int pageSize,
                          HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return dataTableService.getList(id, pageIdx - 1, pageSize, ip);
    }

    @GetMapping(PathResources.get_data_by_datatableId)
    public Object getDataByDataTableId(@RequestParam(required = false) Long id,
                                       @RequestParam(defaultValue = "1") int pageIdx,
                          @RequestParam(defaultValue = "100") int pageSize,
                          HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return dataTableService.getDataByDataTableId(id, pageIdx - 1, pageSize, ip);
    }

    @GetMapping(PathResources.search)
    public Object search(@RequestParam(required = true) Long id,
                                       @RequestParam(required = true) String keyword,
                                       @RequestParam(defaultValue = "1") int pageIdx,
                                       @RequestParam(defaultValue = "100") int pageSize,
                                       HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return dataTableService.search(id, keyword, pageIdx - 1, pageSize, ip);
    }

    @PostMapping(PathResources.sync_schemas)
    public  Object SyncDataSource(@RequestBody DataTableSyncDto dataTableSyncDto,
            HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return dataTableService.syncDatasource(dataTableSyncDto,ip);
    }
}
