package bkav.com.springboot.controllers;

import bkav.com.springboot.models.Dto.*;
import bkav.com.springboot.models.Entities.Workspace;
import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.services.WorkspaceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping(PathResources.Workspace)
@CrossOrigin("*")
public class WorkspaceController {

    @Autowired
    private WorkspaceService workspaceService;

    @GetMapping(PathResources.GET_LIST_Workspace)
    public ResponseEntity<?> getList(@RequestParam(required = false) Long id,
                                                      @RequestParam(required = false) String name,
                                                      @RequestParam(defaultValue = "1") int pageIdx,
                                                      @RequestParam(defaultValue = "100") int pageSize,
                                                      HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return workspaceService.getlist(id,name,ip,pageIdx - 1, pageSize);
    }

    @PostMapping(PathResources.SAVE)
    public ResponseEntity<?> insert(@RequestBody WorkspaceInsertDto dto,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return workspaceService.insert(dto,ip);
    }
    @PutMapping (PathResources.UPDATE)
    public ResponseEntity<?> update(@RequestBody WorkspaceUpdateDto dto,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return workspaceService.update(dto, ip);
    }

    @DeleteMapping(PathResources.DELETE)
    public  ResponseEntity<?> delete(@RequestBody DeleteDto id,
                                     HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return workspaceService.delete(id,ip);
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
        return workspaceService.getSearch(id,keyword,ip,pageIdx - 1, pageSize);
    }

    @PostMapping(PathResources.add_resource)
    public ResponseEntity<?> insert(@RequestBody WorkspaceInsertDataDto dto ,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return workspaceService.insertData(dto,ip);
    }

    @DeleteMapping(PathResources.remove_resource)
    public ResponseEntity<?> RemoveResource(@RequestBody WorkspaceRemoveDataDto dto ,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return workspaceService.removeData(dto,ip);
    }


}
