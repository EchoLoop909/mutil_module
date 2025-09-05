package bkav.com.springboot.controllers;

import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.services.DataTableService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.UUID;

@RestController
@RequestMapping(PathResources.DATA_TABLE)
public class DataTableController {

    @Autowired
    private DataTableService dataTableService;

    @GetMapping(PathResources.GET_TABLE_FIELDS)
    public ResponseEntity<?> getFields(
            @RequestParam String tableId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "100") int size,
            HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = (ip == null || ip.isEmpty()) ? httpServletRequest.getRemoteAddr() : ip;
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";

        return dataTableService.getFields(tableId, ip, page, size);
    }

    @GetMapping(PathResources.GET_DATA)
    public ResponseEntity<?> getData(
            @RequestParam String tableId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "100") int size,
            HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = (ip == null || ip.isEmpty()) ? httpServletRequest.getRemoteAddr() : ip;
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return dataTableService.getData(tableId, ip, page, size);
    }

}
