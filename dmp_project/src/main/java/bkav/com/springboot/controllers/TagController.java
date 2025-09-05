package bkav.com.springboot.controllers;

import bkav.com.springboot.models.Dto.*;
import bkav.com.springboot.models.Dto.GlossaryDto.GlossaryMapRequest;
import bkav.com.springboot.models.Dto.Tag.TagInsertDataDto;
import bkav.com.springboot.models.Dto.Tag.TagInsertDto;
import bkav.com.springboot.models.Dto.Tag.TagRemoveDataDto;
import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.services.TagService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping(PathResources.TAG)
public class TagController {

    private static final Logger logger = LoggerFactory.getLogger(TagController.class);

    @Autowired
    private TagService tagService;

    @GetMapping(PathResources.get_list)
    public ResponseEntity<?> getList(@RequestParam(required = false) Long id,
                                     @RequestParam(required = false) String name,
                                     @RequestParam(defaultValue = "1") int pageIdx,
                                     @RequestParam(defaultValue = "100") int pageSize,
                                     HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return tagService.getlist(id, name, ip, pageIdx - 1, pageSize);
    }

    @PostMapping(PathResources.SAVE)
    public ResponseEntity<?> insert(@RequestBody TagInsertDto dto,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return tagService.insert(dto, ip);
    }

    @PutMapping(PathResources.UPDATE)
    public ResponseEntity<?> update(@RequestBody TagUpdateDto dto,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return tagService.update(dto, ip);
    }

    @DeleteMapping(PathResources.DELETE)
    public ResponseEntity<?> delete(@RequestBody DeleteDto id,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return tagService.delete(id, ip);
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
        return tagService.getSearch(id, keyword, ip, pageIdx - 1, pageSize);
    }

    @PostMapping(PathResources.add_resource)
    public ResponseEntity<?> insert(@RequestBody TagInsertDataDto dto,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return tagService.insertData(dto, ip);
    }

    @DeleteMapping(PathResources.remove_resource)
    public ResponseEntity<?> RemoveResource(@RequestBody TagRemoveDataDto dto,
                                            HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return tagService.removeData(dto, ip);
    }
}
