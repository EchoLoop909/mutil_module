package bkav.com.springboot.services.impl.DataSource;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.config.EnableTenantFilter;
import bkav.com.springboot.models.Dto.DeleteDto;
import bkav.com.springboot.models.Dto.ExportedDatabaseInfoDto;
import bkav.com.springboot.models.Dto.ResponseMess;
import bkav.com.springboot.models.Entities.ActivityLog;
import bkav.com.springboot.models.Entities.ExportedDatabaseInfo;
import bkav.com.springboot.payload.response.MessageResponse;
import bkav.com.springboot.payload.util.Message;
import bkav.com.springboot.payload.util.Status;
import bkav.com.springboot.repository.ActivityLogRepository;
import bkav.com.springboot.repository.ExportedDatabaseInfoRepository;
import bkav.com.springboot.services.DataSource.ExportedDatabaseInfoService;
import bkav.com.springboot.services.impl.JobTitleServiceImpl;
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

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ExportedDatabaseInfoServiceImpl implements ExportedDatabaseInfoService {

    private static final Logger logger = LoggerFactory.getLogger(JobTitleServiceImpl.class);

    @Autowired
    ModelMapper modelMapper;

    @Autowired
    ExportedDatabaseInfoRepository exportedDatabaseInfoRepository;

    @Autowired
    ActivityLogRepository activityLogRepository;

    @Override
    @EnableTenantFilter
    public Object get_list_exported(Long dataSourceId, String databaseTypeName, int pageIdx, int pageSize, String ip) {
        String content = "admin exported database info get list";
        int type = 1;
        try {
            Pageable paging = PageRequest.of(pageIdx, pageSize);
            Page<ExportedDatabaseInfo> pageData;

            if (dataSourceId == null && (databaseTypeName == null || databaseTypeName.trim().isEmpty())) {
                pageData = exportedDatabaseInfoRepository.findAll(paging);
            } else {
                pageData = exportedDatabaseInfoRepository.findExportedInfo(
                        dataSourceId,
//                        databaseTypeName != null ? databaseTypeName.trim() : null,
                        TenantContextHolder.getTenantId(),
                        paging
                );
            }

            // Map entity -> DTO
            List<ExportedDatabaseInfoDto> dtoResults = pageData.getContent()
                    .stream()
                    .map(this::mapToDto)
                    .collect(Collectors.toList());

            logger.info("get list exported database info success page: {} size: {}", pageIdx, pageSize);
            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);

            return ResponseHelper.getResponses(dtoResults, pageData.getTotalElements(), pageData.getTotalPages(), HttpStatus.OK);
        } catch (Exception e) {
            logger.error("error: {}", e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }


    private ExportedDatabaseInfoDto mapToDto(ExportedDatabaseInfo entity) {
        return new ExportedDatabaseInfoDto(
                entity.getDataBackupId(),
                entity.getDatabaseType(),
                entity.getDataSourceId() != null ? entity.getDataSourceId().intValue() : 0,
                entity.getDatabaseTypeName() != null ? entity.getDatabaseTypeName().name() : null,
                entity.getConnectionString(),
                entity.getDateBackup(),
                entity.getFilePath(),
                entity.getFileName(),
                entity.getSize()
        );
    }

    @Override
    public ResponseEntity<?> delete(DeleteDto deleteDto, String ip) {
        String content = "admin exported database info delete";
        int type = 1;
        try {
            ExportedDatabaseInfo e = exportedDatabaseInfoRepository.findById(deleteDto.getId())
                    .orElseThrow(() -> new RuntimeException("Exported database info not found with id " + deleteDto.getId()));

            // 🔹 Xóa file vật lý trên server
            if (e.getFilePath() != null && e.getFileName() != null) {
                Path fileToDelete = Paths.get(e.getFilePath());
                try {
                    Files.deleteIfExists(fileToDelete);
                    logger.info("Deleted file on server: {}", fileToDelete);
                } catch (IOException ioEx) {
                    logger.warn("Could not delete file: {}", fileToDelete, ioEx);
                }
            }

            // 🔹 Xóa record trong DB
            exportedDatabaseInfoRepository.deleteById(deleteDto.getId());

            // 🔹 Ghi log
            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "DELETE");
            activityLogRepository.save(activityLogSave);

            logger.info("delete exported database info success: {}", deleteDto.getId());
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "DELETE SUCCESSFULLY"));

        } catch (Exception ex) {
            logger.error("error: {}", ex.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "DELETE");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponseSearchMess(HttpStatus.EXPECTATION_FAILED, new ResponseMess(50, "Error occurred"));
        }
    }




}
