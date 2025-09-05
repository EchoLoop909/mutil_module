package bkav.com.springboot.controllers;

import bkav.com.springboot.models.Entities.Workspace;
import bkav.com.springboot.models.Entities.WorkspaceManage;
import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.services.WorkspaceManageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping(PathResources.WorkspaceManage)
public class WorkspaceManageController {

    @Autowired
    private WorkspaceManageService workspaceManageService;

//    @GetMapping(PathResources.get_list)
//    public ResponseEntity<?> getList(@RequestParam(required = false) Long id,
//                                     @RequestParam(required = false) String keyword,
//                                     @RequestParam(defaultValue = "1") int pageIdx,
//                                     @RequestParam(defaultValue = "100") int pageSize,
//                                     HttpServletRequest httpServletRequest) {
//        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
//        ip = httpServletRequest.getRemoteAddr();
//        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
//        return workspaceManageService.getlist(id,keyword,ip,pageIdx - 1, pageSize);
//    }
}
