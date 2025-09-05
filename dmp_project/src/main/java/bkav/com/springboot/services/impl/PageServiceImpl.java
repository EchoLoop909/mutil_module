package bkav.com.springboot.services.impl;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.models.Dto.*;
import bkav.com.springboot.models.Entities.ActivityLog;
import bkav.com.springboot.models.Entities.Pages;
import bkav.com.springboot.payload.response.MessageResponse;
import bkav.com.springboot.payload.util.Message;
import bkav.com.springboot.payload.util.Status;
import bkav.com.springboot.repository.ActivityLogRepository;
import bkav.com.springboot.repository.PageRepository;
import bkav.com.springboot.repository.RoleRepository;
import bkav.com.springboot.repository.UserRepository;
import bkav.com.springboot.services.PageService;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class PageServiceImpl implements PageService {

    private static final Logger logger = LoggerFactory.getLogger(PageServiceImpl.class);

    @Autowired
    private PageRepository pageRepository;

    @Autowired
    private ActivityLogRepository activityLogRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private ModelMapper modelMapper;

    private Pages convertToEntity(PageDto pageDto) {
        Pages page = modelMapper.map(pageDto, Pages.class);
        return page;
    }
    private Pages convertToEntity1(PageInsertDto pageInsertDto) {
        Pages page = modelMapper.map(pageInsertDto, Pages.class);
        return page;
    }

//    @Override
//    public Object getList(String name,Long id, int page, int size, String ip) {
//        try {
//            UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication()
//                    .getPrincipal();
//            // tim userId
//            User user = userRepository.getByUsername(userDetails.getUsername());
//            // tim roleId map voi UserId
//
//
//
//
//            System.out.println(userDetails.getUsername() + "   "+userDetails.getAuthorities() +"   "+userDetails.getPassword());
//            List<Pages> pages = new ArrayList<>();
//            Pageable paging = PageRequest.of(page, size);
//            org.springframework.data.domain.Page<Pages> pagePage;
//            if (name == null && id == null)
//                pagePage = pageRepository.findAllByDeleteFalse(paging);
//            else if(name == null && id != null){
//                pagePage = pageRepository.findAllByDeleteFalseAndId(id,paging);
//            }
//            else if(name != null && id == null){
//                pagePage = pageRepository.findAllByDeleteFalseAndNameContaining(name, paging);
//
//            }
//            else
//                pagePage = pageRepository.findAllByDeleteFalse(paging);
//            pages = pagePage.getContent();
//            Map<String, Object> response = new HashMap<>();
//            response.put("pages", pages);
//            response.put("currentPage", (pagePage.getNumber() + 1));
//            response.put("totalItems", pageRepository.findAllByDeleteFalse().size());
//            response.put("totalPages", pagePage.getTotalPages());
//            logger.info("get list page success page: " + page + " size: " + size);
////            Optional<User> user = userRepository.findByUsername(userDetails.getUsername());
////            ActivityLog activityLog = new ActivityLog();
////            if (userDetails.getUsername().equalsIgnoreCase("supper_admin")) {
////                activityLog.setActivityType(ActivityType.SUPPER_ADMIN);
////                activityLog.setContent(Content.SUPPER_ADMIN + " " + Content.GET_LIST_PAGE);
////            } else {
////                activityLog.setActivityType(ActivityType.ADMIN_READ);
////                activityLog.setContent(Content.ADMIN + " " + Content.GET_LIST_PAGE);
////            }
////            activityLog.setUsername(userDetails.getUsername());
////            activityLog.setIp(ip);
////            activityLog.setUserId(user.get().getId());
////            activityLogRepository.save(activityLog);
////            logger.info("insert success activity log");
//            return pages;
//        } catch (Exception e) {
//            logger.error("error: " + e.getMessage());
//            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
//        }
//    }

    @Override
    public Object getListPageByCurrentUser( String ip) {
        String content = "admin page get list";
        int type = 1;
//        UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication()
//                .getPrincipal();
        List<Pages> pages = new ArrayList<>();
        List<Pages> listPage;
//        User user = userRepository.getByUsername(userDetails.getUsername());

           listPage = pageRepository.getAllPageIdByUserId1(Long.valueOf(67));
        if(listPage.size() == 0){
            ActivityLog activityLogSave = new ActivityLog(type,ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            logger.info("insert success activity log");
            return pages;
        }
        ActivityLog activityLogSave = new ActivityLog(type,ip, 67L, "admin", content, new Date(), "GET");
        activityLogRepository.save(activityLogSave);
        logger.info("insert success activity log");
        return listPage;
    }


    @Override
    public Object getList(String name,Long id, int page, int size, String ip) {
        String content = "admin page get list";
        int type = 1;
        try {
//            UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication()
//                    .getPrincipal();


//            System.out.println(userDetails.getUsername() + "   "+userDetails.getAuthorities() +"   "+userDetails.getPassword());
            List<Pages> pages = new ArrayList<>();
            Pageable paging = PageRequest.of(page, size);
            org.springframework.data.domain.Page<Pages> pagePage;
            if (name == null && id == null)
                pagePage = pageRepository.findAllByDeleteFalse(paging);
            else if(name == null && id != null){
                pagePage = pageRepository.findAllByDeleteFalseAndId(id,paging);
            }
            else if(name != null && id == null){
                pagePage = pageRepository.findAllByDeleteFalseAndNameContaining(name, paging);

            }
            else
                pagePage = pageRepository.findAllByDeleteFalse(paging);
            pages = pagePage.getContent();
            Map<String, Object> response = new HashMap<>();
            response.put("pages", pages);
            response.put("currentPage", (pagePage.getNumber() + 1));
            response.put("totalItems", pageRepository.findAllByDeleteFalse().size());
            response.put("totalPages", pagePage.getTotalPages());
            logger.info("get list page success page: " + page + " size: " + size);
//            Optional<User> user = userRepository.findByUsername(userDetails.getUsername());
//            ActivityLog activityLog = new ActivityLog();
//            if (userDetails.getUsername().equalsIgnoreCase("supper_admin")) {
//                activityLog.setActivityType(ActivityType.SUPPER_ADMIN);
//                activityLog.setContent(Content.SUPPER_ADMIN + " " + Content.GET_LIST_PAGE);
//            } else {
//                activityLog.setActivityType(ActivityType.ADMIN_READ);
//                activityLog.setContent(Content.ADMIN + " " + Content.GET_LIST_PAGE);
//            }
//            activityLog.setUsername(userDetails.getUsername());
//            activityLog.setIp(ip);
//            activityLog.setUserId(user.get().getId());
//            activityLogRepository.save(activityLog);
//            logger.info("insert success activity log");
            ActivityLog activityLogSave = new ActivityLog(type,ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            logger.info("insert success activity log");
            return pages;
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(type,ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            logger.info("insert success activity log");
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

    @Override
    public ResponseEntity<?> insert(PageInsertDto page, String ip) {
        String content = "admin page insert";
        int type = 1;
        try {
            if (page.getName() == null) {
                ActivityLog activityLogSave = new ActivityLog(type,ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLogSave);
                logger.info("insert success activity log");
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK,new ResponseMess(50,"PageName not empty"));            } else {
                Optional<Pages> per = pageRepository.findByName(page.getName());
                if (per.isPresent()) {
                    ActivityLog activityLogSave = new ActivityLog(type,ip, 67L, "admin", content, new Date(), "POST");
                    activityLogRepository.save(activityLogSave);
                    logger.info("insert success activity log");
                    return ResponseHelper.getResponseSearchMess(HttpStatus.OK,new ResponseMess(50,"PageName already exsits"));
                } else {
//                    UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication()
//                            .getPrincipal();
                    Pages page1 = new Pages();
//                    String username = userDetails.getUsername();
                    page.setCreatedBy("admin");
                    page.setUpdatedBy("admin");
                    page.setCreateTime(new Date());
                    page.setUpdateTime(new Date());
                    page.setDelete(false);
                    page.setStatus(true);
                    page1 = convertToEntity1(page);
                    pageRepository.save(page1);
                    logger.info("insert success page name: " + page.getName());
                    ActivityLog activityLogSave = new ActivityLog(type,ip, 67L, "admin", content, new Date(), "POST");
                    activityLogRepository.save(activityLogSave);
                    logger.info("insert success activity log");
                    return ResponseHelper.getResponseSearchMess(HttpStatus.OK,new ResponseMess(0,"SUCCESS"));
                }
            }
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0,ip, 67L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLogSave);
            logger.info("insert success activity log");
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50,"Error exception"));
        }
    }

    @Override
    public ResponseEntity<?> update(PageDto page, String ip) {
        String content = "admin page update";
        int type = 1;
        try {
            Optional<Pages> page1 = pageRepository.findById(Long.valueOf(page.getId()));
            logger.info("page not exits id: " + page1);
            if (page1.isPresent() == false ) {
                logger.info("page not exits id: " + page.getId());
                ActivityLog activityLogSave = new ActivityLog(type,ip, 67L, "admin", content, new Date(), "PUT");
                activityLogRepository.save(activityLogSave);
                logger.info("insert success activity log");
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK,new ResponseMess(50,"PageId not exsits"));
            } else {
//                UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication()
//                        .getPrincipal();
//                String username = userDetails.getUsername();
                Pages page2 = new Pages();
                page.setId(page1.get().getId());
                page.setCreatedBy("admin");
                page.setUpdatedBy("admin");
                page.setCreateTime(page1.get().getCreateTime());
                page.setUpdateTime(new Date());
                page2 = convertToEntity(page);
                logger.info("..." + page2.getName());
                BeanUtils.copyProperties(page2, page1.get());
                logger.info("..." + page1.get().getName());
                pageRepository.save(page1.get());
                logger.info("update success page name: " + page.getName());
                ActivityLog activityLogSave = new ActivityLog(type,ip, 67L, "admin", content, new Date(), "PUT");
                activityLogRepository.save(activityLogSave);
                logger.info("insert success activity log");
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK,new ResponseMess(0,"SUCCESS"));
            }
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0,ip, 67L, "admin", content, new Date(), "PUT");
            activityLogRepository.save(activityLogSave);
            logger.info("insert success activity log");
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50,"Error exception"));
        }
    }

    @Override
    public ResponseEntity<?> delete(DeleteDto pageDeleteDto, String ip) {
        String content = "admin page delete";
        int type = 1;
        try {
            if (!pageRepository.existsById(Long.valueOf(pageDeleteDto.getId()))) {
                logger.info("page not exits id: " + pageDeleteDto.getId());
                ActivityLog activityLogSave = new ActivityLog(type,ip, 67L, "admin", content, new Date(), "DELETE");
                activityLogRepository.save(activityLogSave);
                logger.info("insert success activity log");
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK,new ResponseMess(50,"PageId not exsits"));
            } else {
                Optional<Pages> per = pageRepository.findById(Long.valueOf(pageDeleteDto.getId()));
                pageRepository.delete(per.get());
                logger.info("delete success page id: " + pageDeleteDto.getId());
//                UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication()
//                        .getPrincipal();
                ActivityLog activityLogSave = new ActivityLog(type,ip, 67L, "admin", content, new Date(), "DELETE");
                activityLogRepository.save(activityLogSave);
                logger.info("insert success activity log");
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK,new ResponseMess(0,"SUCCESS"));
            }
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0,ip, 67L, "admin", content, new Date(), "DELETE");
            activityLogRepository.save(activityLogSave);
            logger.info("insert success activity log");
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50,"Error exception"));
        }
    }
}
