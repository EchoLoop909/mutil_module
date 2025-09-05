package bkav.com.springboot.controllers;

import bkav.com.springboot.models.Dto.CatalogInsertDto;
import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.services.CatalogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping(PathResources.CATALOG)
public class CatalogsController {

    Logger logger = LoggerFactory.getLogger(CatalogsController.class);

    @Autowired
    private CatalogService catalogService;

    @GetMapping(PathResources.GET_CATALOGS)
    public ResponseEntity<?> getList(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String typeCatalog,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return catalogService.getCatalogs(name, typeCatalog, page, size, ip);
    }

    @PostMapping(PathResources.CREATE_CATALOG)
    public ResponseEntity<?> insertCatalog(@RequestBody CatalogInsertDto catalogInsertDto,
            HttpServletRequest httpServletRequest) {
        logger.info("Received catalog: " + catalogInsertDto.toString());
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return catalogService.createCatalog(catalogInsertDto, ip);
    }

}
