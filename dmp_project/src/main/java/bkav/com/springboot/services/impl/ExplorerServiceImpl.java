package bkav.com.springboot.services.impl;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.config.EnableTenantFilter;
import bkav.com.springboot.models.Dto.ExplorerCreateDTO;
import bkav.com.springboot.models.Dto.ExplorerDto;
import bkav.com.springboot.models.Entities.*;
import bkav.com.springboot.payload.response.MessageResponse;
import bkav.com.springboot.payload.util.Message;
import bkav.com.springboot.payload.util.Status;
import bkav.com.springboot.repository.ActivityLogRepository;
import bkav.com.springboot.repository.ExplorerRepository;
import bkav.com.springboot.repository.TagRepository;
import bkav.com.springboot.repository.TenantRepository;
import bkav.com.springboot.services.ExplorerService;
import bkav.com.springboot.tenant.TenantContextHolder;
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

import static jxl.biff.FormatRecord.logger;

@Service
public class ExplorerServiceImpl implements ExplorerService {
    private static final Logger logger = LoggerFactory.getLogger(ExplorerServiceImpl.class);

    @Autowired
    ActivityLogRepository activityLogRepository;

    @Autowired
    private ExplorerRepository explorerRepository;
    @Autowired
    private TenantRepository tenantRepository;
    @Autowired
    private TagRepository tagRepository;

    @Override
    @EnableTenantFilter
    public ResponseEntity<?> getList( Long id,String ip,int page,int size) {
        int type = 1;
        String content = "admin get list start";
        try {
            logger.info("Search id={}, tenantId={}", id, TenantContextHolder.getTenantId());
            List<Explorer> results = new ArrayList<>();
            Pageable paging = PageRequest.of(page, size);
            Page<Explorer> explorerPage;
            if (id == null) {
                explorerPage = explorerRepository.findAll(paging);
                results = explorerPage.getContent();
                logger.info("All explorer not found");
                ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
                activityLogRepository.save(activityLogSave);
            }else {
                explorerPage = explorerRepository.findExplorer(id, TenantContextHolder.getTenantId(),paging);
                results = explorerPage.getContent();
                logger.info("Fetching explorer with provided search parameters.");
            }
            logger.info("get list explorer success page: " + page + " size: " + size);
            ActivityLog activityLogSave = new ActivityLog(type, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponses(results,explorerPage.getTotalElements(), explorerPage.getTotalPages(), HttpStatus.OK);
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

    @Override
    public ResponseEntity<?> insert(ExplorerCreateDTO dto, String ip) {
        int type = 1;
        String content = "admin insert explorer start";
        try {
            Tenant tenant = tenantRepository.findById(TenantContextHolder.getTenantId())
                    .orElseThrow(() -> new RuntimeException("Tenant not found in database"));
            Explorer explorer = new Explorer();

            explorer.setTenant(tenant);
            explorer.setParentId(dto.getParentId());
            explorer.setPathSuffix(dto.getPathSuffix());
            explorer.setLength(dto.getLength());
            explorer.setPermission(dto.getPermission());
            explorer.setReplication(dto.getReplication());
            explorer.setType(dto.getType());
            explorer.setPath(dto.getPath());
            explorer.setBlockSize(dto.getBlockSize());
            explorer.setAccessTime(dto.getAccessTime());
            explorer.setIsRoot(dto.getIsRoot());
            explorer.setOwner(dto.getOwner());
            explorer.setOwnerType(dto.getOwnerType());
            explorer.setIsRecyleBin(dto.getIsRecyleBin());
            explorer.setSummary(dto.getSummary());
            Tag tag  = tagRepository.findById(dto.getTagId())
                    .orElseThrow(() -> new RuntimeException("Tag not found in database"));
            explorer.setTag(tag);

            explorer.setDateCreated(new Date());
            explorer.setDateModified(new Date());

            explorerRepository.save(explorer);

            logger.info("Insert explorer success, id={}", explorer.getId());
            activityLogRepository.save(new ActivityLog(type, ip, 67L, "admin", content, new Date(), "POST"));

            return ResponseEntity.ok(new MessageResponse(Status.SUCCESS, "Insert explorer success", false, true));
        } catch (Exception e) {
            logger.error("error: {}", e.getMessage(), e);
            activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "POST"));
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

    @Override
    public ResponseEntity<?> update(Long id, ExplorerDto dto, String ip) {
        int type = 1;
        String content = "admin update explorer start";
        try {
            Explorer existing = explorerRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Explorer not found"));

            // Partial update
            if (dto.getParentId() != null) existing.setParentId(dto.getParentId());
            if (dto.getPathSuffix() != null) existing.setPathSuffix(dto.getPathSuffix());
            if (dto.getLength() != null) existing.setLength(dto.getLength());
            if (dto.getPermission() != null) existing.setPermission(dto.getPermission());
            if (dto.getReplication() != null) existing.setReplication(dto.getReplication());
            if (dto.getType() != null) existing.setType(dto.getType());
            if (dto.getPath() != null) existing.setPath(dto.getPath());
            if (dto.getBlockSize() != null) existing.setBlockSize(dto.getBlockSize());
            if (dto.getAccessTime() != null) existing.setAccessTime(dto.getAccessTime());
            if (dto.getIsRoot() != null) existing.setIsRoot(dto.getIsRoot());
            if (dto.getOwner() != null) existing.setOwner(dto.getOwner());
            if (dto.getOwnerType() != null) existing.setOwnerType(dto.getOwnerType());
            if (dto.getIsRecyleBin() != null) existing.setIsRecyleBin(dto.getIsRecyleBin());
            if (dto.getSummary() != null) existing.setSummary(dto.getSummary());

            existing.setDateModified(new Date());

            explorerRepository.save(existing);

            logger.info("Update explorer success, id={}", id);
            activityLogRepository.save(new ActivityLog(type, ip, 67L, "admin", content, new Date(), "PUT"));

            return ResponseEntity.ok(new MessageResponse(Status.SUCCESS, "Update explorer success", false, true));
        } catch (Exception e) {
            logger.error("error: {}", e.getMessage(), e);
            activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "PUT"));
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

    @Override
    public ResponseEntity<?> delete(Long id, String ip) {
        int type = 1;
        String content = "admin delete explorer start";
        try {
            Explorer explorer = explorerRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Explorer not found"));

            // Nếu cần kiểm tra explorer con trước khi xóa
            boolean hasChildren = explorerRepository.existsByParentId(id);
            if (hasChildren) {
                return ResponseEntity.badRequest()
                        .body(new MessageResponse(Status.FAIL, "Cannot delete explorer with children", false, true));
            }

            explorerRepository.delete(explorer);

            logger.info("Delete explorer success, id={}", id);
            activityLogRepository.save(new ActivityLog(type, ip, 67L, "admin", content, new Date(), "DELETE"));

            return ResponseEntity.ok(new MessageResponse(Status.SUCCESS, "Delete explorer success", false, true));
        } catch (Exception e) {
            logger.error("error: {}", e.getMessage(), e);
            activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "DELETE"));
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }


}
