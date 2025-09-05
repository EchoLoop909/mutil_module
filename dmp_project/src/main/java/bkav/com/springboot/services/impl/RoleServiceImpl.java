package bkav.com.springboot.services.impl;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.config.EnableTenantFilter;
import bkav.com.springboot.models.Dto.*;
import bkav.com.springboot.models.Entities.*;
import bkav.com.springboot.payload.response.MessageResponse;
import bkav.com.springboot.payload.util.Message;
import bkav.com.springboot.payload.util.Status;
import bkav.com.springboot.repository.*;
import bkav.com.springboot.services.RoleService;
import bkav.com.springboot.tenant.TenantContextHolder;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RoleServiceImpl implements RoleService {

    @Autowired
    ModelMapper modelMapper;

    private static final Logger logger = LoggerFactory.getLogger(RoleService.class);

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private RolePageRepository rolePageRepository;

    //    @Autowired
//    private RolePermissionRepository rolePermissionRepository;
    @Autowired
    private PageRepository pageRepository;
    @Autowired
    private PermissionRepository permissionRepository;
    @Autowired
    private ActivityLogRepository activityLogRepository;

    @Autowired
    private TenantRepository tenantRepository;

    @Autowired
    private UserRepository userRepository;

    private PermissionRoleGetLIstDto convertToDto(Permission permission) {
        PermissionRoleGetLIstDto permissionRoleGetLIstDto = modelMapper.map(permission, PermissionRoleGetLIstDto.class);
        return permissionRoleGetLIstDto;
    }
    private PageRoleDTO convertToEntity2(Pages pages) {
        PageRoleDTO page = modelMapper.map(pages, PageRoleDTO.class);
        return page;
    }

    @Override
    public ResponseEntity<?> getList(String name, Long id, int page, int size, String ip) {
        String content = "admin role get list";
        int type = 1;
        try {
            List<RoleGroup> roles = new ArrayList<>();
            Pageable paging = PageRequest.of(page, size);
            Page<RoleGroup> pageRole;
            if (name == null && id == null)
                pageRole = roleRepository.findAllByDeleteFalse(paging);
            else if (id == null && name != null) {
                pageRole = roleRepository.findAllByDeleteFalseAndNameContaining(name.trim(), paging);

                if (pageRole.isEmpty()) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(new MessageResponse(Status.NOT_EXITS, "Không tìm thấy role với tên: " + name, false, true));
                }
            }
            else {
                pageRole = roleRepository.findAllByDeleteFalseAndId(id, paging);
            }

            if (pageRole.isEmpty()) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new MessageResponse(Status.EXCEPTION, "Không tìm thấy id hoac name phù hợp", false, true));
            }

            roles = pageRole.getContent();

            long totalElements = pageRole.getTotalElements();
            int totalPages = pageRole.getTotalPages();

            logger.info("get list role success page: " + page + " size: " + size);
            ActivityLog activityLogSave = new ActivityLog(type,ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            return ResponseHelper.getResponses(roles, totalElements, totalPages, HttpStatus.OK);
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            ActivityLog activityLogSave = new ActivityLog(0,ip, 67L, "admin", content, new Date(), "GET");
            activityLogRepository.save(activityLogSave);
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

    @Override
    public ResponseEntity<?> getListPermisionRole(Long role_id, int page, int size, String ip) {
        try {
//            UserDetails userDetails = (UserDetails) SecurityContextHolder.getContext().getAuthentication()
//                    .getPrincipal();
            List<Permission> permissionList = new ArrayList<>();
            permissionList = permissionRepository.findAllByDeleteFalse();
            List<PermissionRoleGetLIstDto> permissionRoleGetLIstDtos = new ArrayList<>();

            for (int i = 0; i < permissionList.size(); i++) {
                PermissionRoleGetLIstDto permissionRoleGetLIstDto = new PermissionRoleGetLIstDto();
                permissionRoleGetLIstDto.setId(permissionList.get(i).getId());
//                permissionRoleGetLIstDto.setNameRole(permissionList.get(i).getNameRole());
                permissionRoleGetLIstDto.setModulePermission(permissionList.get(i).getModulePermission());
                permissionRoleGetLIstDto.setNamePermission(permissionList.get(i).getNamePermission());
                permissionRoleGetLIstDto.setCreateTime(permissionList.get(i).getCreateTime());
                permissionRoleGetLIstDto.setUpdateTime(permissionList.get(i).getUpdateTime());
                permissionRoleGetLIstDto.setCreateBy(permissionList.get(i).getCreateBy());
                permissionRoleGetLIstDto.setUpdateBy(permissionList.get(i).getUpdateBy());
                permissionRoleGetLIstDto.setStatus(permissionList.get(i).isStatus());
                permissionRoleGetLIstDto.setDelete(permissionList.get(i).isDelete());
                permissionRoleGetLIstDto.setRole(false);
                permissionRoleGetLIstDtos.add(permissionRoleGetLIstDto);
            }
            if(role_id == null){
                return ResponseHelper.getResponse(permissionRoleGetLIstDtos, permissionRoleGetLIstDtos.size(), HttpStatus.OK);
            }else {
                RoleGroup roleGroup = roleRepository.getById(role_id);
                List<Permission> permissionListbyRole = roleGroup.getPermissions();
                for (int i = 0; i < permissionRoleGetLIstDtos.size(); i++) {
                    for (int j = 0; j < permissionListbyRole.size(); j++) {
                        if(permissionRoleGetLIstDtos.get(i).getId() == permissionListbyRole.get(j).getId()){
                            permissionRoleGetLIstDtos.get(i).setRole(true);
                        }
                    }
                }
            }

            Pageable paging = PageRequest.of(page, size);
            Page<RoleGroup> pageRole;
            logger.info("get list role success page: " + page + " size: " + size);
            logger.info("insert success activity log");
            return ResponseHelper.getResponse(permissionRoleGetLIstDtos, permissionRoleGetLIstDtos.size(), HttpStatus.OK);
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50,"Error exception"));        }
    }

    @EnableTenantFilter
    @Override
    public ResponseEntity<?> insert(RoleGroupPagePermissionInsertDto role, String ip) {
        String content = "adert";
        int type = 1;
        try {
            // Validate input
            if (role.getName() == null || role.getName().trim().isEmpty()) {
                ActivityLog activityLog = new ActivityLog(type, ip, 67L, "admin", content + " - failed: name is null", new Date(), "POST");
                activityLogRepository.save(activityLog);
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Tên vai trò không hợp lệ"));
            }
            // Check if role group name already exists
            Optional<RoleGroup> existingRole = roleRepository.findByNameAndTenant_TenantId(role.getName(), TenantContextHolder.getTenantId());
            if (existingRole.isPresent()) {
                String message = "Tên role group '" + role.getName() + "' đã tồn tại trong hệ thống!";
                ActivityLog activityLog = new ActivityLog(type, ip, 67L, "admin", content + " - failed: " + message, new Date(), "POST");
                activityLogRepository.save(activityLog);
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Đã tồn tại vai trò trong hệ thống"));
            }
            // Create new RoleGroup
            RoleGroup roleGroup = new RoleGroup();
            roleGroup.setName(role.getName().trim());
//            roleGroup.setDescription(role.getDescription() != null ? role.getDescription().trim() : "");
            if (role.getDescription() != null && !role.getDescription().trim().isEmpty()) {
                roleGroup.setDescription(role.getDescription().trim());
            }
            roleGroup.setStatus(true);
            roleGroup.setDelete(false);
            roleGroup.setCreateTime(new Date());
            roleGroup.setUpdateTime(new Date());

            // Get current user from SecurityContext
            String username = getCurrentUsername();
            roleGroup.setCreatedBy(username);
            roleGroup.setUpdatedBy(username);

            // Set tenant
            Optional<Tenant> tenant = tenantRepository.findById(TenantContextHolder.getTenantId());
            if (tenant.isEmpty()) {
                return ResponseEntity.badRequest().body(new MessageResponse(Status.FAIL, "Tenant không tồn tại", true, false));
            }

            // Handle permissions
            List<Permission> permissions = new ArrayList<>();
            if (role.getPermissions() != null || !role.getPermissions().isEmpty()) {
                permissions = permissionRepository.findAllByIdInAndTenant_TenantId(
                        role.getPermissions().stream().map(Long::valueOf).collect(Collectors.toList()),
                        TenantContextHolder.getTenantId()
                );
            }
            roleGroup.setPermissions(permissions);

            // Handle users
            List<User> users = new ArrayList<>();
            roleGroup.setUsers(users);

            roleGroup.setTenant(tenant.get());
            roleGroup.setDelete(false);
            roleGroup.setStatus(role.isStatus());
            // Save role group
            roleGroup = roleRepository.save(roleGroup);
            logger.info("Successfully inserted role group: {}", roleGroup.getName());
            ActivityLog activityLog = new ActivityLog(type, ip, 67L, username, content + " - success: role " + roleGroup.getName(), new Date(), "POST");
            activityLogRepository.save(activityLog);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "Role group created successfully"));

        } catch (Exception e) {
            logger.error("Error inserting role group: {}", e.getMessage(), e);
            ActivityLog activityLog = new ActivityLog(type, ip, 67L, "admin", content + " - failed: " + e.getMessage(), new Date(), "POST"
            );
            activityLogRepository.save(activityLog);
            return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR, new ResponseMess(50, "Error creating role group: " + e.getMessage())
            );
        }
    }
    // Helper method to get current username
    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserDetails) {
            return ((UserDetails) authentication.getPrincipal()).getUsername();
        }
        return "system";
    }

    @EnableTenantFilter
    @Override
    @Transactional
    public ResponseEntity<?> update(RoleGroupPagePermissionUpdateDto roleDto, String ip) {
        final String content = "admin role update";
        final int type = 1;

        try {
            if (roleDto == null || roleDto.getRole_Id() == null) {
                logger.info("roleDto null hoặc thiếu role_Id");
                activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "PUT"));
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK,
                        new ResponseMess(50, "Thiếu dữ liệu cập nhật"));
            }

            Optional<RoleGroup> roleOpt = roleRepository.findById(roleDto.getRole_Id());
            if (roleOpt.isEmpty()) {
                logger.info("role không tồn tại, id: " + roleDto.getRole_Id());
                activityLogRepository.save(new ActivityLog(type, ip, 67L, "admin", content, new Date(), "PUT"));
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK,
                        new ResponseMess(50, "Mã vai trò không tồn tại"));
            }

            RoleGroup role = roleOpt.get();

            // ====== XỬ LÝ PERMISSIONS ======
            // Quy ước:
            //  - null  => giữ nguyên
            //  - []    => clear hết
            //  - [0]   => coi như rỗng (Swagger mặc định) => clear hết
            if (roleDto.getPermissions() != null) {
                List<Long> permissionIds = roleDto.getPermissions().stream()
                        .filter(Objects::nonNull)
                        .map(Integer::longValue)
                        .filter(id -> id != null && id > 0)  // loại 0/âm
                        .distinct()
                        .collect(Collectors.toList());

                List<Permission> permissions = permissionIds.isEmpty()
                        ? Collections.emptyList()
                        : permissionRepository.findAllById(permissionIds);

                if (!permissionIds.isEmpty() && permissions.size() != permissionIds.size()) {
                    Set<Long> found = permissions.stream().map(Permission::getId).collect(Collectors.toSet());
                    List<Long> notFound = permissionIds.stream().filter(id -> !found.contains(id)).collect(Collectors.toList());
                    logger.warn("Permission ID không tồn tại: " + notFound);
                    return ResponseHelper.getResponseSearchMess(HttpStatus.OK,
                            new ResponseMess(50, "Một số quyền không tồn tại: " + notFound));
                }

                role.getPermissions().clear();
                role.getPermissions().addAll(permissions);
            }

            // ====== XỬ LÝ USERS ======
            if (roleDto.getUsers() != null) {
                List<Long> userIds = roleDto.getUsers().stream()
                        .filter(Objects::nonNull)
                        .map(Integer::longValue)
                        .filter(id -> id != null && id > 0)  // loại 0/âm
                        .distinct()
                        .collect(Collectors.toList());

                List<User> users = userIds.isEmpty()
                        ? Collections.emptyList()
                        : userRepository.findAllById(userIds);

                if (!userIds.isEmpty() && users.size() != userIds.size()) {
                    Set<Long> found = users.stream().map(User::getId).collect(Collectors.toSet());
                    List<Long> notFound = userIds.stream().filter(id -> !found.contains(id)).collect(Collectors.toList());
                    logger.warn("User ID không tồn tại: " + notFound);
                    return ResponseHelper.getResponseSearchMess(HttpStatus.OK,
                            new ResponseMess(50, "Một số người dùng không tồn tại: " + notFound));
                }

                role.getUsers().clear();
                role.getUsers().addAll(users);
            }

            // ====== METADATA & LƯU ======
            role.setStatus(roleDto.isStatus());
            role.setDescription(roleDto.getDescription());
            role.setUpdateTime(new Date());
            roleRepository.save(role);

            logger.info("update success role name: " + role.getName());
            activityLogRepository.save(new ActivityLog(type, ip, 67L, "admin", content, new Date(), "PUT"));

            // Trả về danh sách user hiện tại của role (sau cập nhật)
            List<UserGetDto> userDtos = role.getUsers().stream()
                    .map(u -> modelMapper.map(u, UserGetDto.class))
                    .collect(Collectors.toList());

            return ResponseHelper.buildResponse("update successfuly", HttpStatus.OK);

        } catch (Exception e) {
            logger.error("error: " + e.getMessage(), e);
            activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "PUT"));
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK,
                    new ResponseMess(50, "Error exception"));
        }
    }



    @Override
    public ResponseEntity<?> delete(DeleteDto deleteDto, String ip) {
        String content = "admin role delete";
        int type = 1;
        try {
            RoleGroup role = roleRepository.getById(Long.valueOf(deleteDto.getId()));
            if (!roleRepository.existsById(Long.valueOf(deleteDto.getId()))) {
                logger.info("role not exits id: " + deleteDto.getId());
                ActivityLog activityLogSave = new ActivityLog(type,ip, 67L, "admin", content, new Date(), "DELETE");
                activityLogRepository.save(activityLogSave);
                return ResponseEntity.ok(new MessageResponse(Status.EXITS, Message.EXITS, true, false));
            } else {
                roleRepository.deleteById(Long.valueOf(deleteDto.getId()));
                logger.info("delete success role id: " + deleteDto.getId());

                logger.info("delete success activity log");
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
    public  Page<RoleGroup> findAllRoleByTenant( int page, int size, String ip) {
        Pageable pageable = PageRequest.of(page - 1, size);
        return roleRepository.findAllByTenant_TenantId(TenantContextHolder.getTenantId(), pageable);
    }
}
