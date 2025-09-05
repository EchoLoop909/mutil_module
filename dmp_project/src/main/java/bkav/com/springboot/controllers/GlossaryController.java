package bkav.com.springboot.controllers;


import bkav.com.springboot.models.Dto.DeleteDto;
import bkav.com.springboot.models.Dto.GlossaryCreateDTO;
import bkav.com.springboot.models.Dto.GlossaryDto.GlossaryMapRequest;
import bkav.com.springboot.models.Dto.GlossaryDto.GlossaryRemoveDataDto;
import bkav.com.springboot.models.Dto.GlossaryDto.GlossaryUpdateDto;
import bkav.com.springboot.models.Dto.TagCreateDTO;
import bkav.com.springboot.models.Dto.WorkspaceRemoveDataDto;
import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.services.GlossaryService;
import bkav.com.springboot.services.TagService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping(PathResources.GLOSSARY)
public class GlossaryController {

    private static final Logger logger = LoggerFactory.getLogger(TagController.class);

    @Autowired
    private GlossaryService glossaryService;

    @GetMapping(PathResources.get_list)
    public ResponseEntity<?> getGlossary(
            @RequestParam(required = false) String name,
//            @RequestParam(defaultValue = "1") int page,
//            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request) {

        String ip = extractIp(request);
        return glossaryService.getList(name, ip);
    }

    //
    @PostMapping(PathResources.CREATE)
    public ResponseEntity<?> createGlossary(
            @RequestBody GlossaryCreateDTO tagCreateDTO,
            HttpServletRequest request) {

        logger.info("Received tag: {}", tagCreateDTO);
        String ip = extractIp(request);
        return glossaryService.insert(tagCreateDTO, ip);
    }

    @PutMapping(PathResources.UPDATE)
    public ResponseEntity<?> updateGlossary(
            @RequestBody GlossaryUpdateDto glossaryUpdateDto,
            HttpServletRequest request) {

        logger.info("Update tag id={}, data={}", glossaryUpdateDto.getId(), glossaryUpdateDto);
        String ip = extractIp(request);
        return glossaryService.update(glossaryUpdateDto, ip);
    }

    //
    @DeleteMapping(PathResources.DELETE)
    public ResponseEntity<?> deleteGlossary(
            @RequestBody DeleteDto dto,
            HttpServletRequest request) {

        logger.info("Delete tag id={}", dto);
        String ip = extractIp(request);
        return glossaryService.delete(dto, ip);
    }

    @GetMapping(PathResources.get_search)
    public ResponseEntity<?> getSearch(@RequestParam Long id,
                                       @RequestParam(required = false) String keyword,
                                       @RequestParam(defaultValue = "1") int pageIdx,
                                       @RequestParam(defaultValue = "100") int pageSize,
                                       HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return glossaryService.getSearch(id,keyword,ip,pageIdx - 1, pageSize);
    }


    @PostMapping(PathResources.add_resource)
    public ResponseEntity<?> map(@RequestBody GlossaryMapRequest req) {

       return glossaryService.mapGlossaryToRecord(req);

    }

    @DeleteMapping(PathResources.remove_resource)
    public ResponseEntity<?> RemoveResource(@RequestBody GlossaryRemoveDataDto dto ,
                                            HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return glossaryService.removeData(dto,ip);
    }


    private String extractIp(HttpServletRequest request) {
        String ip = request.getHeader("X-FORWARDED-FOR");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        if ("0:0:0:0:0:0:0:1".equals(ip)) {
            ip = "127.0.0.1";
        }
        return ip;
    }
}
