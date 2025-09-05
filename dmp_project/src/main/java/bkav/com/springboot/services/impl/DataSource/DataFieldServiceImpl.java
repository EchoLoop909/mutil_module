package bkav.com.springboot.services.impl.DataSource;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.config.EnableTenantFilter;
import bkav.com.springboot.models.Dto.ResponseMess;
import bkav.com.springboot.models.Entities.ActivityLog;
import bkav.com.springboot.models.Entities.DataSource.DMPDataField;
import bkav.com.springboot.repository.ActivityLogRepository;
import bkav.com.springboot.repository.DataSource.DMPDataFieldRepository;
import bkav.com.springboot.services.DataSource.DataFieldService;
import bkav.com.springboot.tenant.TenantContextHolder;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class DataFieldServiceImpl implements DataFieldService {
    private static final Logger logger = LoggerFactory.getLogger(DataFieldServiceImpl.class);

    @Autowired
    private ActivityLogRepository activityLogRepository;

    @Autowired
    private DMPDataFieldRepository dataFieldRepository;

    @Autowired
    ModelMapper modelMapper;

    @Override
    @EnableTenantFilter
    public Object getList(Long id, int pageIdx, int pageSize, String ip) {
        String content = "admin data field get list";
        int type = 1;
        try {
            List<DMPDataField> dataFields = new ArrayList<>();
            Pageable paging = PageRequest.of(pageIdx, pageSize);
            Page<DMPDataField> pageTest;
            if (id == null){
                pageTest = dataFieldRepository.findAll(paging);
            } else {
                pageTest = dataFieldRepository.findFields(id, TenantContextHolder.getTenantId(), paging);
            }
            dataFields = pageTest.getContent();
            logger.info("get list data field success page: " + pageIdx + " size: " + pageIdx);
            ActivityLog activityLogSave = new ActivityLog(type,ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            logger.info("insert success activity log");
            return ResponseHelper.getResponses(dataFields, pageTest.getTotalElements(), pageTest.getTotalPages(), HttpStatus.OK);
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0,ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50,"Error exception"));
        }
    }
}
