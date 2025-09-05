package bkav.com.springboot.services.impl;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.config.EnableTenantFilter;
import bkav.com.springboot.models.Dto.DeleteDto;
import bkav.com.springboot.models.Dto.JobtitleInsertDto;
import bkav.com.springboot.models.Dto.JobtitleUpdateDto;
import bkav.com.springboot.models.Dto.ResponseMess;
import bkav.com.springboot.models.Entities.ActivityLog;
import bkav.com.springboot.models.Entities.Jobtitles;
import bkav.com.springboot.models.Entities.Tenant;
import bkav.com.springboot.payload.response.MessageResponse;
import bkav.com.springboot.payload.util.*;
import bkav.com.springboot.repository.ActivityLogRepository;
import bkav.com.springboot.repository.JobTitleRespository;
import bkav.com.springboot.repository.TenantRepository;
import bkav.com.springboot.services.JobTitleService;
import bkav.com.springboot.tenant.TenantContextHolder;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class JobTitleServiceImpl implements JobTitleService {

    private static final Logger logger = LoggerFactory.getLogger(JobTitleServiceImpl.class);

    @Autowired
    private JobTitleRespository jobTitleRespository;

    @Autowired
    ModelMapper modelMapper;

    @Autowired
    ActivityLogRepository activityLogRepository;

    @Autowired
    private  TenantRepository tenantRepository;

    @EnableTenantFilter
    @Override
    public Object get_list(String JobTitlesName, Long id, int pageIdx, int pageSize, String ip) {
        String content = "admin jobtitle get list";
        int type = 1;
        try {
            List<Jobtitles> results = new ArrayList<>();
            Pageable paging = PageRequest.of(pageIdx, pageSize);
            Page<Jobtitles> jobtitlesPage;
            if(JobTitlesName == null && id == null){
                jobtitlesPage = jobTitleRespository.findAll(paging);
                results = jobtitlesPage.getContent();
            }else{
                jobtitlesPage= jobTitleRespository.findJobtitles(TenantContextHolder.getTenantId(), id, JobTitlesName != null ? JobTitlesName.trim() : null, paging);
                results = jobtitlesPage.getContent();
            }
            logger.info("get list jobtitle success page: " + pageIdx + " size: " + pageSize);
            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponses(results, jobtitlesPage.getTotalElements(), jobtitlesPage.getTotalPages(), HttpStatus.OK);
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

    @EnableTenantFilter
    @Override
    public ResponseEntity<?> delete(DeleteDto deleteDto, String ip) {
        String content = "admin jobtitle delete";
        int type = 1;
        try {
            jobTitleRespository.deleteById(deleteDto.getId());
            ActivityLog activityLogSave = new ActivityLog(type,ip, 67L, "admin", content, new Date(), "DELETE");
            activityLogRepository.save(activityLogSave);
            logger.info("delete jobtitle success: " + deleteDto.getId());
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "DELETE SUCCESSFULLY"));
        } catch (Exception e) {
            logger.error("error" + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0,ip, 67L, "admin", content, new Date(), "DELETE");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.EXPECTATION_FAILED, new ResponseMess(50, "Error excepted"));
        }
    }

    @EnableTenantFilter
    @Override
    public ResponseEntity<?> insert_data(JobtitleInsertDto jobtitleDto, String ip) {
        String content = "admin jobtitle insert";
        int type = 1;
        try {
            Jobtitles raw = jobTitleRespository.findByName(TenantContextHolder.getTenantId(), jobtitleDto.getJobTitlesName());
            if(raw != null){
                ActivityLog activityLogSave = new ActivityLog(type,ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLogSave);
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Name already exist"));
            }else{
                Jobtitles jobtitles = new Jobtitles();
                jobtitles = modelMapper.map(jobtitleDto, Jobtitles.class);
                jobtitles.setCreateBy("admin");
                jobTitleRespository.save(jobtitles);
                ActivityLog activityLogSave = new ActivityLog(type,ip, 67L, "admin", content, new Date(), "POST");
                activityLogRepository.save(activityLogSave);
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "INSERT SUCCESSFULLY"));
            }
        } catch (Exception e) {
            logger.error("error" + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0,ip, 67L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error excepted"));
        }
    }

    @EnableTenantFilter
    @Override
    public ResponseEntity<?> update(JobtitleUpdateDto dto, String ip) {
        String content = "admin jobtitle update";
        int type = 1;
        try {
            if (!jobTitleRespository.existsById(dto.getJobTitlesId())) {
                logger.info("jobtitle not exits id: " + dto.getJobTitlesId());
                ActivityLog activityLogSave = new ActivityLog(type,ip, 67L, "admin", content, new Date(), "PUT");
                activityLogRepository.save(activityLogSave);
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK,new ResponseMess(50,"JobtitleId not exsits"));
            }
            else {
                Jobtitles raw = jobTitleRespository.getById(dto.getJobTitlesId());
                Jobtitles results = modelMapper.map(dto, Jobtitles.class);
                results.setUpdateBy("admin");
                results.setCreate_time(raw.getCreate_time());
                results.setCreateBy(raw.getCreateBy());
                results.setModify_time(new Date());
                Tenant tenant = new Tenant();
                tenant = tenantRepository.findById(TenantContextHolder.getTenantId())
                        .orElseThrow(() -> new RuntimeException("Tenant not found with ID: " + TenantContextHolder.getTenantId()));
                results.setTenant(tenant);
                results.setTenant(tenant);
                jobTitleRespository.save(results);
                logger.info("insert success activity log");
                ActivityLog activityLogSave = new ActivityLog(type,ip, 67L, "admin", content, new Date(), "PUT");
                activityLogRepository.save(activityLogSave);
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK,new ResponseMess(0,"SUCCESS"));
            }
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0,ip, 67L, "admin", content, new Date(), "PUT");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50,"Error exception"));
        }
    }
}



