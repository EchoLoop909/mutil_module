package bkav.com.springboot.controllers.DataSource;

import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.services.DataSource.DataFieldService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping(PathResources.DATA_FIELD_DMP)
@CrossOrigin(maxAge = 3600)
public class DMPDataFieldController {
    @Autowired
    private DataFieldService dataFieldService;
    private static final Logger logger = LoggerFactory.getLogger(DMPDataFieldController.class);

    @GetMapping(PathResources.get_list)
    public Object getList(@RequestParam(required = false) Long id,
                          @RequestParam(defaultValue = "1") int pageIdx,
                          @RequestParam(defaultValue = "100") int pageSize,
                          HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return dataFieldService.getList(id, pageIdx - 1, pageSize, ip);
    }
}
