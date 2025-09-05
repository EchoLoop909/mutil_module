package bkav.com.springboot.controllers.DataSource;


import bkav.com.springboot.models.Dto.DataSourceDto.DataSourceInsertDto;
import bkav.com.springboot.models.Dto.DataSourceDto.DataSourceUpdateDto;
import bkav.com.springboot.models.Dto.DataSourceDto.DeleteDto;
import bkav.com.springboot.models.Dto.DataSourceDto.TestConnectionDSDto;
import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.services.DataSource.DataSourceInteService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

@RestController
@RequestMapping(PathResources.DATA_SOURCE_INTE)
@CrossOrigin(maxAge = 3600)
public class DataSourceInteController {
    @Autowired
    private DataSourceInteService dataSourceService;
    private static final Logger logger = LoggerFactory.getLogger(DataSourceInteController.class);

    @GetMapping(PathResources.GET_LIST)
    @CrossOrigin("*")
    public Object getList(@RequestParam(defaultValue = "1") int pageIdx,
                          @RequestParam(defaultValue = "100") int pageSize,
                          @RequestParam(required = false) Long id,
                          @RequestParam(required = false) String name,
                          HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if(ip.equals("0:0:0:0:0:0:0:1")) ip ="127.0.0.1";
        logger.info("success controller");
        return dataSourceService.getList(id, name, pageIdx-1, pageSize, ip);
    }

//    @GetMapping(PathResources.GET_LIST_DataService)
//    @CrossOrigin("*")
//    public Object getListByDataService(@RequestParam(defaultValue = "1") int pageIdx,
//                          @RequestParam(defaultValue = "100") int pageSize,
//                          @RequestParam(required = true) Long id,
//                          HttpServletRequest httpServletRequest) {
//        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
//        ip = httpServletRequest.getRemoteAddr();
//        if(ip.equals("0:0:0:0:0:0:0:1")) ip ="127.0.0.1";
//        logger.info("success controller");
//        return dataSourceService.getListByDataService(id, pageIdx-1, pageSize, ip);
//    }

//    @PostMapping(PathResources.insert_data)
//    public ResponseEntity<?> insert(@Valid @RequestBody DataSourceInsertDto dataSourceInsertDto,
//                                    @RequestParam (defaultValue = "CMS") String channel,
//                                    @RequestParam (defaultValue = "l4qf79ck") String transid,
//                                    BindingResult bindingResult,
//                                    HttpServletRequest httpServletRequest) {
//        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
//        ip = httpServletRequest.getRemoteAddr();
//        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
//        return dataSourceService.insert(dataSourceInsertDto, ip);
//    }



    @PostMapping(PathResources.insert)
    public ResponseEntity<?> insertDatasourceSingle(@Valid @RequestBody DataSourceInsertDto dataSourceInsertDto,
                                    @RequestParam (defaultValue = "CMS") String channel,
                                    @RequestParam (defaultValue = "l4qf79ck") String transid,
                                    BindingResult bindingResult,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return dataSourceService.insertDataSource(dataSourceInsertDto, ip);
    }

    @PostMapping("testconnection")
    @CrossOrigin("*")
    public ResponseEntity<?> testConnection(@RequestBody TestConnectionDSDto dto,
                                            @RequestParam (defaultValue = "CMS") String channel,
                                            @RequestParam (defaultValue = "l4qf79ck") String transid,
                                            HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return dataSourceService.testConnection(dto);
    }
    @PutMapping(PathResources.update)
    public ResponseEntity<?> update(@RequestBody DataSourceUpdateDto dto,
                                    @RequestParam (defaultValue = "CMS") String channel,
                                    @RequestParam (defaultValue = "l4qf79ck") String transid,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return dataSourceService.update(dto, ip);
    }

    @PutMapping(PathResources.updatedata)
    public ResponseEntity<?> updateDataSource(@RequestBody DataSourceUpdateDto dto,
                                    @RequestParam (defaultValue = "CMS") String channel,
                                    @RequestParam (defaultValue = "l4qf79ck") String transid,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return dataSourceService.updateSingle(dto, ip);
    }
    @DeleteMapping(PathResources.DELETE)
    public ResponseEntity<?> delete(@RequestBody DeleteDto deleteDto,
                                    @RequestParam (defaultValue = "CMS") String channel,
                                    @RequestParam (defaultValue = "l4qf79ck") String transid,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return dataSourceService.delete(deleteDto, ip);
    }

    @GetMapping(PathResources.Get_list_by_dataSourceID)
    @CrossOrigin("*")
    public Object getByDataSourceInteId(@RequestParam(required = true) Long id,
                                       HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if(ip.equals("0:0:0:0:0:0:0:1")) ip ="127.0.0.1";
        logger.info("success controller");
        return dataSourceService.getByDataSourceId(id, ip);
    }


}
