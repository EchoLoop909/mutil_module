package bkav.com.springboot.controllers;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.models.Dto.DeleteDto;
import bkav.com.springboot.models.Dto.PageDto;
import bkav.com.springboot.models.Dto.PageInsertDto;
import bkav.com.springboot.models.Entities.Pages;
import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.repository.PageRepository;
import bkav.com.springboot.services.PageService;
import bkav.com.springboot.services.impl.PageServiceImpl;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.Authorization;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping(PathResources.PAGE)

@CrossOrigin(maxAge = 3600)
public class PageController {

    private static final Logger logger = LoggerFactory.getLogger(PageServiceImpl.class);

    @Autowired
    private PageService pageService;

    @Autowired
    private PageRepository pageRepository;

    @Autowired
    private ModelMapper modelMapper;

    private PageDto convertToDto(Pages page) {
        PageDto pageDto = modelMapper.map(page, PageDto.class);
        return pageDto;
    }

    @GetMapping(PathResources.GET_LIST)
    public Object getList(@RequestParam(required = false) String name,
                          @RequestParam(required = false) Long id,
                                     @RequestParam(defaultValue = "1") int page,
                                     @RequestParam(defaultValue = "100") int size,
                                     HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        List<Pages> pages = (List<Pages>) pageService.getList(name,id,(page - 1), size, ip);
        //logger.info("54561:" + pages.get(0).getParentId());
        List<PageDto> result = pages.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
        System.out.println("logvoday  ");
        return ResponseHelper.getResponse(result,pageRepository.findAll().size(), HttpStatus.OK);
    }

    //@ApiOperation(value = "", authorizations = {@Authorization(value = "jwtToken")})
    @GetMapping(PathResources.GetPageByCurrentUser)
    //@PreAuthorize("hasPermission('ADMIN', 'READ') or hasPermission('MANAGER', 'READ')")
    public Object getListPageByCurrentUser(
                          HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        List<Pages> pages = (List<Pages>) pageService.getListPageByCurrentUser( ip);

        //logger.info("54561:" + pages.get(0).getParentId());
//        List<PageDto> result = pages.stream()
//                .map(this::convertToDto)
//                .collect(Collectors.toList());

        return ResponseHelper.getResponse(pages,pages.size(), HttpStatus.OK);
    }

    //@ApiOperation(value = "", authorizations = {@Authorization(value = "jwtToken")})
    @PostMapping(PathResources.SAVE)
//    //@PreAuthorize("hasPermission('PAGE', 'CREATE')")
    //@PreAuthorize("hasPermission('ADMIN', 'READ') or hasPermission('MANAGER', 'READ')")
    public ResponseEntity<?> insert(@Valid @RequestBody PageInsertDto page, HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return pageService.insert(page, ip);
    }

    //@ApiOperation(value = "", authorizations = {@Authorization(value = "jwtToken")})
    @PostMapping(PathResources.UPDATE)
//    //@PreAuthorize("hasPermission('PAGE', 'UPDATE')")
    //@PreAuthorize("hasPermission('ADMIN', 'READ') or hasPermission('MANAGER', 'READ')")

    public ResponseEntity<?> update(@Valid @RequestBody PageDto page,
                                //    @RequestParam Long id,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
      //   return pageService.update(page, id, ip);
        return pageService.update(page, ip);
    }

    //@ApiOperation(value = "", authorizations = {@Authorization(value = "jwtToken")})
    @PostMapping(PathResources.DELETE)
//    //@PreAuthorize("hasPermission('PAGE', 'DELETE')")
    //@PreAuthorize("hasPermission('ADMIN', 'READ') or hasPermission('MANAGER', 'READ')")

    public ResponseEntity<?> delete(@RequestBody DeleteDto deleteDto,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return pageService.delete(deleteDto, ip);
    }
}
