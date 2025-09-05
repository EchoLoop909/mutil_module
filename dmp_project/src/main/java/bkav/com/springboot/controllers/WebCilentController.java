package bkav.com.springboot.controllers;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.payload.util.WebClientConfig;
import bkav.com.springboot.services.AccountService;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.Authorization;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping(PathResources.ES)
@CrossOrigin(maxAge = 3600)
public class WebCilentController {
    private static final Logger logger = LoggerFactory.getLogger(WebCilentController.class);

    private WebClientConfig WebClientConfig = new WebClientConfig();

    @Value("${es.uri}")
    private String esUri;


    @GetMapping(PathResources.getIndex)
    public Object getList(
            @RequestParam(defaultValue = "1") int pageIdx,
            @RequestParam(defaultValue = "100") int pageSize,
            HttpServletRequest httpServletRequest) {
        System.out.printf("ELK-------->");
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        WebClientConfig webClientConfig = new WebClientConfig(esUri + "_stats");
        //return  webClientConfig;
        return ResponseHelper.getResponse(webClientConfig, 1, HttpStatus.OK);
    }

    //@ApiOperation(value = "", authorizations = {@Authorization(value = "jwtToken")})
    @GetMapping(PathResources.getColumn)
    @CrossOrigin("*")
    //@PreAuthorize("hasPermission('ADMIN', 'READ') or hasPermission('MANAGER', 'READ')")
    public ResponseEntity<?> getListColumn(@RequestParam(required = false) String index,
                                           @RequestParam(defaultValue = "1") int pageIdx,
                                           @RequestParam(defaultValue = "100") int pageSize,
                                           HttpServletRequest httpServletRequest) {
        try {
            JSONObject column = WebClientConfig.GetColumn(esUri  + index + "/_mapping", index);
            //return  webClientConfig;
            return ResponseHelper.getResponse(column.toString(), 1, HttpStatus.OK);
//            logger.info(column.toString());
//            JSONObject out = new JSONObject();
//            out.put("totalPage",1);
//            out.put("Status", 0 );
//            out.put("Errors", "{ code:  " + 0 +", message: SUCCESS }");
//            out.put("isOk", true);
//            out.put("isError", false);
//            out.put("Object", column.toString());
//            return ResponseEntity.ok(out);
        } catch (Exception e) {
            logger.error(e.getMessage());
            return null;
        }
    }


//    public ResponseEntity<?> TestPush(@RequestParam(required = false) String name,
//                                     @RequestParam(required = false) Long id,
//                                     @RequestParam(defaultValue = "1") int page,
//                                     @RequestParam(defaultValue = "100") int size,
//                                     HttpServletRequest httpServletRequest) {
//        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
//        ip = httpServletRequest.getRemoteAddr();
//        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
//        // ResponseEntity<?> userList = accountService.getList(name, id, (page - 1), size, ip);
//        return accountService.getList(name, id, (page - 1), size, ip);
//        //  return accountService.getList(name, id, (page - 1), size, ip);
//    }




}
