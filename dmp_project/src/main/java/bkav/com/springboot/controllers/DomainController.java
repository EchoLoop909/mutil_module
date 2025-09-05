package bkav.com.springboot.controllers;

import bkav.com.springboot.models.DomainMapRequest;
import bkav.com.springboot.models.Dto.*;
import bkav.com.springboot.models.Dto.GlossaryDto.GlossaryMapRequest;
import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.services.DomainService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;

@RestController
@RequestMapping(PathResources.Domain)

@CrossOrigin(maxAge = 3600)
public class DomainController {

    @Autowired
    private DomainService domainService;

    @PostMapping(PathResources.Domain_insert)
    public ResponseEntity<?> insertDomain(@Valid  @RequestBody DomainInsertDto dto, HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1"))  ip = "127.0.0.1";
        return domainService.insertDomain(dto, ip);
    }

    @PutMapping(PathResources.Domain_update)
    public ResponseEntity<?> updateDomain(@Valid @RequestBody DomainUpdateDTO dto,
                                          HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1"))  ip = "127.0.0.1";
        return domainService.updateDomain(dto, ip);
    }

    @DeleteMapping(PathResources.Domain_delete)
    public ResponseEntity<?> delete(@RequestBody DeleteDto deleteDto,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return domainService.delete(deleteDto, ip);
    }


    @GetMapping(PathResources.GetAll_Domain)
    public ResponseEntity<?> getListDomains(
            @RequestParam (required = false) Long id,
            @RequestParam(required = false) String name,
            @RequestParam(defaultValue = "0") int pageIdx,
            @RequestParam(defaultValue = "10") int pageSize,
            HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";

        return domainService.getListDomains(id,name, pageIdx, pageSize,ip);
    }

    @GetMapping(PathResources.get_search_domain)
    public ResponseEntity<?> getSearch(@RequestParam Long id,
                                       @RequestParam(required = false) String keyword,
                                       @RequestParam(defaultValue = "1") int pageIdx,
                                       @RequestParam(defaultValue = "100") int pageSize,
                                       HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return domainService.getSearch(id,keyword,ip,pageIdx - 1, pageSize);
    }


//    @GetMapping(PathResources.get_list_domain)
//    public ResponseEntity<?> getDomains(
//            @RequestParam(required = false) String name,
////            @RequestParam(defaultValue = "1") int page,
////            @RequestParam(defaultValue = "10") int size,
//            HttpServletRequest httpServletRequest) {
//        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
//        ip = httpServletRequest.getRemoteAddr();
//        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
//        return domainService.getList(name, ip);
//    }


//    @PostMapping(PathResources.add_resource_domail)
//    public ResponseEntity<?> map(@RequestBody DomainMapRequest req) {
//        return domainService.mapGlossaryToRecord(req);
//    }

    @PostMapping(PathResources.add_resource)
    public ResponseEntity<?> insert(@RequestBody DomainInsertDataDto dto ,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return domainService.insertData(dto,ip);
    }

    @DeleteMapping(PathResources.remove_resource)
    public ResponseEntity<?> RemoveResource(@RequestBody DomainRemoveDataDto dto ,
                                            HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return domainService.removeData(dto,ip);
    }
}
