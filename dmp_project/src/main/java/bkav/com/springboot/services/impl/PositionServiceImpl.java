package bkav.com.springboot.services.impl;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.config.EnableTenantFilter;
import bkav.com.springboot.models.Dto.DeleteDto;
import bkav.com.springboot.models.Dto.PositionInsertDto;
import bkav.com.springboot.models.Dto.PositionUpdateDto;
import bkav.com.springboot.models.Dto.ResponseMess;
import bkav.com.springboot.models.Entities.ActivityLog;
import bkav.com.springboot.models.Entities.Position;
import bkav.com.springboot.models.Entities.Tenant;
import bkav.com.springboot.repository.ActivityLogRepository;
import bkav.com.springboot.repository.PositionRespository;
import bkav.com.springboot.repository.TenantRepository;
import bkav.com.springboot.services.PositionService;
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
public class PositionServiceImpl implements PositionService {

    private static final Logger logger = LoggerFactory.getLogger(PositionServiceImpl.class);

    @Autowired
    private ActivityLogRepository activityLogRepository;

    @Autowired
    private PositionRespository positionRespository;

    @Autowired
    ModelMapper modelMapper;
    @Autowired
    private TenantRepository tenantRepository;


    @EnableTenantFilter
    @Override
    public Object get_list(String name, Long id, int pageIdx, int pageSize, String ip) {
        String content = "admin jobtitle get list";
        int type = 1;
        try {
            List<Position> positions = new ArrayList<>();
            Pageable paging = PageRequest.of(pageIdx, pageSize);
            Page<Position> pageTest;
            if (name == null && id == null){
                pageTest = positionRespository.findAll(paging);
            } else {
                pageTest = positionRespository.findPositions(TenantContextHolder.getTenantId(), id, name != null ? name.trim() : "", paging);
            }
            positions = pageTest.getContent();

            logger.info("get list Position success page: " + pageIdx + " size: " + pageIdx);
            ActivityLog activityLogSave = new ActivityLog(type,ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            logger.info("insert success activity log");
            return ResponseHelper.getResponses(positions, pageTest.getTotalElements(), pageTest.getTotalPages(), HttpStatus.OK);
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0,ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50,"Error exception"));
        }
    }

    @EnableTenantFilter
    @Override
    public ResponseEntity<?> delete(DeleteDto deleteDto, String ip) {
        String content = "admin position delete";
        int type = 1;
        try {
            if (!positionRespository.existsById(Long.valueOf(deleteDto.getId()))) {
                logger.info("Position not exits id: " + deleteDto.getId());
                ActivityLog activityLogSave = new ActivityLog(type,ip, 67L, "admin", content, new Date(), "DELETE");
                activityLogRepository.save(activityLogSave);
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK,new ResponseMess(50,"PositionId not exsits"));
            } else {
                positionRespository.deleteById(Long.valueOf(deleteDto.getId()));
                logger.info("delete success Position id: " + deleteDto.getId());
                ActivityLog activityLogSave = new ActivityLog(type,ip, 67L, "admin", content, new Date(), "DELETE");
                activityLogRepository.save(activityLogSave);
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK,new ResponseMess(0,"SUCCESS"));
            }
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0,ip, 67L, "admin", content, new Date(), "DELETE");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50,"Error exception"));
        }
    }

    @EnableTenantFilter
    @Override
    public ResponseEntity<?> insert_data(PositionInsertDto positionInsertDto, String ip) {
        String content = "admin position insert";
        int type = 1;
        try {
            String[] words = positionInsertDto.getName().split("\\s+");
            String short_name = "";
            for (String word : words) {
                if (!word.isEmpty()) {
                    char firstLetter = word.charAt(0);
                    short_name += firstLetter;
                }
            }
            Position position = new Position();
            position = modelMapper.map(positionInsertDto, Position.class);
            position.setCreateBy("admin");
            position.setUpdateBy("admin");
            position.setShortname(short_name);
            positionRespository.save(position);
            logger.info("insert position success");
            ActivityLog activityLogSave = new ActivityLog(type,ip, 67L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLogSave);
            logger.info("insert success activity log");
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK,new ResponseMess(0,"SUCCESS"));
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0,ip, 67L, "admin", content, new Date(), "POST");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50,"Error exception"));
        }
    }
    @EnableTenantFilter
    @Override
    public ResponseEntity<?> update(PositionUpdateDto position, String ip) {
        String content = "admin position update";
        int type = 1;
        try {
            String[] words = position.getName().split("\\s+");
            String short_name = "";
            for (String word : words) {
                if (!word.isEmpty()) {
                    char firstLetter = word.charAt(0);
                    short_name += firstLetter;
                }
            }
            Position position_raw = positionRespository.getById(position.getId());
            if (position_raw == null) {
                ActivityLog activityLogSave = new ActivityLog(type,ip, 67L, "admin", content, new Date(), "PUT");
                activityLogRepository.save(activityLogSave);
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK,new ResponseMess(50,"PositionId not exsits"));
            } else {
                Position results = modelMapper.map(position, Position.class);
                results.setUpdateBy("admin");
                results.setCreate_time(position_raw.getCreate_time());
                results.setCreateBy(position_raw.getCreateBy());
                results.setModify_time(new Date());
                results.setShortname(short_name);
                Tenant tenant = new Tenant();
                tenant = tenantRepository.findById(TenantContextHolder.getTenantId())
                        .orElseThrow(() -> new RuntimeException("Tenant not found with ID: " + TenantContextHolder.getTenantId()));
                results.setTenant(tenant);
                positionRespository.save(results);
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
