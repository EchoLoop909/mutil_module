package bkav.com.springboot.services.impl;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.config.EnableTenantFilter;
import bkav.com.springboot.models.Dto.DeleteDto;
import bkav.com.springboot.models.Dto.ResponseMess;
import bkav.com.springboot.models.Dto.UserInsertDto;
import bkav.com.springboot.models.Dto.UserUpdateDto;
import bkav.com.springboot.models.Entities.ActivityLog;
import bkav.com.springboot.models.Entities.Tenant;
import bkav.com.springboot.models.Entities.User;
import bkav.com.springboot.payload.response.MessageResponse;
import bkav.com.springboot.payload.util.Message;
import bkav.com.springboot.payload.util.Status;
import bkav.com.springboot.repository.ActivityLogRepository;
import bkav.com.springboot.repository.TenantRepository;
import bkav.com.springboot.repository.UserRepository;
import bkav.com.springboot.services.UserService;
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

import javax.validation.ConstraintViolation;
import javax.validation.Validator;
import java.util.*;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);
    @Autowired
    private Validator validator;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ActivityLogRepository activityLogRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private TenantRepository tenantRepository;

    @Override
    @EnableTenantFilter
    public Object getList(String fullname, Long id, int pageIdx, int pageSize, String ip) {
        String content = "admin user get list";
        int type = 1;
        try {
            Pageable paging = PageRequest.of(pageIdx, pageSize);
            Page<User> page;

            if (fullname == null && id == null) {
                page = userRepository.findAll(paging);
            } else {
                page = userRepository.findUsers(id, fullname != null ? fullname.trim() : null, TenantContextHolder.getTenantId(), paging);
            }

            ActivityLog log = new ActivityLog(type, ip, 100L, "admin", content, new Date(), "GET");
            activityLogRepository.save(log);

            return ResponseHelper.getResponses(page.getContent(), page.getTotalElements(), page.getTotalPages(), HttpStatus.OK);
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            activityLogRepository.save(new ActivityLog(0, ip, 100L, "admin", content, new Date(), "GET"));
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

    private boolean isValidEmail(String email) {
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        return email != null && email.matches(emailRegex);
    }

    @Override
    @EnableTenantFilter
    public ResponseEntity<?> insert(UserInsertDto dto, String ip) {
        String content = "admin user insert";
        int type = 1;
        try {
            Set<ConstraintViolation<UserInsertDto>> violations = validator.validate(dto);
            if (!violations.isEmpty()) {
                String errorMessage = violations.iterator().next().getMessage();
                return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST, new ResponseMess(1, errorMessage));
            }

            if (userRepository.existsByUsernameOrEmail(dto.getUsername(), dto.getEmail())) {
                return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST, new ResponseMess(1, "Username or email already exists"));
            }

            User user = modelMapper.map(dto, User.class);

            if (!isValidEmail(dto.getEmail())) {
                return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST,
                        new ResponseMess(2, "Email không đúng định dạng"));
            }

            if (userRepository.existsByUsernameOrEmail(dto.getUsername(), dto.getEmail())) {
                return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST,
                        new ResponseMess(1, "Username hoặc Email đã tồn tại"));
            }
            user.setCreateTime(new Date());
            user.setCreatedBy("admin");
            user.setUpdateTime(new Date());
            user.setUpdatedBy("admin");
            user.setPassword(dto.getPassword());
            Tenant tenant = tenantRepository.findById(TenantContextHolder.getTenantId())
                    .orElseThrow(() -> new RuntimeException("Tenant not found"));
            user.setTenant(tenant);
            userRepository.save(user);

            activityLogRepository.save(new ActivityLog(type, ip, 100L, "admin", content, new Date(), "POST"));
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "INSERT SUCCESSFULLY"));
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            activityLogRepository.save(new ActivityLog(0, ip, 100L, "admin", content, new Date(), "POST"));
            return ResponseHelper.getResponseSearchMess(HttpStatus.EXPECTATION_FAILED, new ResponseMess(50, "Error exception"));
        }
    }

    @Override
    public ResponseEntity<?> update(UserUpdateDto dto, String ip) {
        String content = "admin user update";
        int type = 1;
        try {
            if (!dto.getMobile().matches("\\d{10}")) {
                Map<String, String> errorResponse = new HashMap<>();
                errorResponse.put("mobile", "Phone number must be exactly 10 digits");
                return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
            }

            Optional<User> rawUser = userRepository.findById(dto.getId());
            if (!rawUser.isPresent()) {
                return ResponseHelper.getResponseSearchMess(HttpStatus.NOT_FOUND, new ResponseMess(404, "User not found"));
            }

            if (!isValidEmail(dto.getEmail())) {
                return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST,
                        new ResponseMess(2, "Email không đúng định dạng"));
            }

            if (userRepository.existsByUsernameOrEmail(dto.getUsername(), dto.getEmail())) {
                return ResponseHelper.getResponseSearchMess(HttpStatus.BAD_REQUEST,
                        new ResponseMess(1, "Username hoặc Email đã tồn tại"));
            }

            User user = modelMapper.map(dto, User.class);

            user.setUpdateTime(new Date());
            user.setUpdatedBy("admin");
            user.setCreateTime(rawUser.get().getCreateTime());
            user.setCreatedBy(rawUser.get().getCreatedBy());
            user.setPassword("$2a$10$ZgWE0BKOLIQqAIv6Nid6i.ehpPIjQeGYKh7LuFRMPqux3oCU2QNI.");

            Tenant tenant = new Tenant();
            tenant = tenantRepository.findById(TenantContextHolder.getTenantId())
                    .orElseThrow(() -> new RuntimeException("Tenant not found with ID: " + TenantContextHolder.getTenantId()));
            user.setTenant(tenant);

            userRepository.save(user);

            activityLogRepository.save(new ActivityLog(type, ip, 100L, "admin", content, new Date(), "PUT"));
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "UPDATE SUCCESSFULLY"));
        }  catch (Exception e) {
        logger.error("🔥 Error when updating user", e);
        try {
            activityLogRepository.save(new ActivityLog(0, ip, 100L, "admin", content, new Date(), "PUT"));
        } catch (Exception logEx) {
            logger.error("❌ Error when writing activity log", logEx);
        }

        return ResponseHelper.getResponseSearchMess(HttpStatus.EXPECTATION_FAILED, new ResponseMess(50, "Error exception")
        );
        }
    }

    @Override
    public ResponseEntity<?> delete(DeleteDto deleteDto, String ip) {
        String content = "admin user delete";
        int type = 1;
        try {
            userRepository.deleteById(deleteDto.getId());

            activityLogRepository.save(new ActivityLog(type, ip, 100L, "admin", content, new Date(), "DELETE"));
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "DELETE SUCCESSFULLY"));
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            activityLogRepository.save(new ActivityLog(0, ip, 100L, "admin", content, new Date(), "DELETE"));
            return ResponseHelper.getResponseSearchMess(HttpStatus.EXPECTATION_FAILED, new ResponseMess(50, "Error exception"));
        }
    }
}
