package bkav.com.springboot.services.impl;

import bkav.com.springboot.ResHelper.ResponseHelper;
import bkav.com.springboot.config.EnableTenantFilter;
import bkav.com.springboot.models.Dto.*;
import bkav.com.springboot.models.Entities.*;
import bkav.com.springboot.payload.response.MessageResponse;
import bkav.com.springboot.payload.util.*;
import bkav.com.springboot.repository.*;
import bkav.com.springboot.services.ActivityLogService;
import bkav.com.springboot.services.PermissionService;
import bkav.com.springboot.tenant.TenantContextHolder;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PermissionServiceImpl implements PermissionService {

    private static final Logger logger = LoggerFactory.getLogger(PermissionService.class);

    @Autowired
    private PermissionRepository permissionRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private ActivityLogRepository activityLogRepository;
    @Autowired
    private ActivityLogService  activityLogService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TenantRepository tenantRepository;

    @Autowired
    ModelMapper modelMapper;
    @Autowired
    private UserCurrent userCurrent;

    private Permission convertToEntity(PermissionInsertDto permissionDto) {
        Permission permission = modelMapper.map(permissionDto, Permission.class);

        return permission;
    }

    private <E> Object convertToDto1(Permission permission) {
        RolePermissionDto rolePermissionDto = modelMapper.map(permission, RolePermissionDto.class);
        return rolePermissionDto;
    }
    private Object convertToEntity2(Object e ) {
        Object permission = modelMapper.map(e, Object.class);

        return permission;
    }

    @EnableTenantFilter
    @Override
    public ResponseEntity<?> getList(String name, Long id, int page, int size, String ip) {
        String content = "admin permission get list";
        int type = 1;
        try {
            Pageable paging = PageRequest.of(page, size, Sort.by("id").descending());
            Page<Permission> pagePermission;

            if (name == null && id == null) {
                pagePermission = permissionRepository.findAllByDeleteFalseAndTenantId(TenantContextHolder.getTenantId(), paging);
            }
            else if (id == null) {

                pagePermission = permissionRepository.findAllByDeleteFalseAndNamePermissionContainingAndTenantId( name.trim(),TenantContextHolder.getTenantId(), paging);
            } else {

                pagePermission = permissionRepository.findAllByDeleteFalseAndIdAndTenantId(  id,TenantContextHolder.getTenantId(),  paging);
            }

            if (pagePermission.isEmpty()) {
                return ResponseHelper.buildResponse(pagePermission.getContent(),HttpStatus.OK);


            }

            List<PermissionDto> permissionDtos = pagePermission.getContent().stream().map(p -> {
                PermissionDto dto = new PermissionDto();
                dto.setId(p.getId());
                dto.setNamePermission(p.getNamePermission());
                dto.setModulePermission(p.getModulePermission());
                dto.setDescription(p.getDescription());
                // Map sang danh sách RoleGroupDto thay vì List<String>
                List<RoleGroupDTO> roleGroupDtos = p.getRoleGroupList().stream().map(roleGroup -> {
                    RoleGroupDTO rgDto = new RoleGroupDTO();
                    rgDto.setId(roleGroup.getId());
                    rgDto.setName(roleGroup.getName());
                    return rgDto;
                }).collect(Collectors.toList());

                dto.setRoleGroupNames(roleGroupDtos);
                return dto;
            }).collect(Collectors.toList());

            long totalElements = pagePermission.getTotalElements();
            int totalPages = pagePermission.getTotalPages();

            logger.info("get list permission success page: " + page + " size: " + size);
            activityLogRepository.save(new ActivityLog(type, ip, 67L, "admin", content, new Date(), "GET"));
            return ResponseHelper.getResponses(permissionDtos, totalElements, totalPages, HttpStatus.OK);

        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            activityLogRepository.save(new ActivityLog(0, ip, 67L, "admin", content, new Date(), "GET"));
            return ResponseEntity.badRequest().body(new MessageResponse(Status.EXCEPTION, Message.EXCEPTION, false, true));
        }
    }

    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserDetails) {
            return ((UserDetails) authentication.getPrincipal()).getUsername();
        }
        return "system";
    }

    @EnableTenantFilter
    @Override
    public ResponseEntity<?> insert(PermissionInsertDto dto, String ip) {
        String content = "insert permission";
        int type = 1;

        try {
            // Validate dữ liệu
            if (dto.getNamePermission() == null || dto.getNamePermission().trim().isEmpty()) {
                activityLogRepository.save(new ActivityLog(type, ip, 67L, "admin", content + " - failed: namePermission is null", new Date(), "POST"));
                return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR, new ResponseMess(50, "Tên quyền không được để trống" ));

            }

            // Check quyền đã tồn tại theo namePermission + tenant
            Optional<Permission> existing = permissionRepository.findByNamePermissionAndTenant_TenantId(
                    dto.getNamePermission().trim(), TenantContextHolder.getTenantId());

            if (existing.isPresent()) {
                String msg = "Permission với tên '" + dto.getNamePermission() + "' đã tồn tại!";
                activityLogRepository.save(new ActivityLog(type, ip, 67L, "admin", content + " - failed: " + msg, new Date(), "POST"));


                return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR, new ResponseMess(50, msg ));

            }

            // Lấy tenant
            Optional<Tenant> tenant = tenantRepository.findById(TenantContextHolder.getTenantId());
            if (tenant.isEmpty()) {

                return ResponseEntity.badRequest().body(new MessageResponse(Status.NULL, "Tenant không tồn tại", true, false));

            }

            // Lấy username
            String username = getCurrentUsername();

            // Tạo mới Permission
            Permission permission = new Permission();
            permission.setNamePermission(dto.getNamePermission().trim());
            permission.setModulePermission(dto.getModulePermission() != null ? dto.getModulePermission().trim() : "");
            permission.setDescription(dto.getDescription() != null ? dto.getDescription().trim() : "");

            permission.setCreateBy(username);
            permission.setUpdateBy(username);
            permission.setCreateTime(new Date());
            permission.setUpdateTime(new Date());

            permission.setStatus(true);
            permission.setDelete(false);
            permission.setTenant(tenant.get());

            // Gán các RoleGroup nếu có
            if (dto.getRoleId() != null && !dto.getRoleId().isEmpty()) {
                List<RoleGroup> roleGroups = roleRepository.findAllById(dto.getRoleId())
                        .stream()
                        .filter(rg -> rg.getTenant().getTenantId().equals(TenantContextHolder.getTenantId()))
                        .collect(Collectors.toList());

                if (roleGroups.size() != dto.getRoleId().size()) {

                    return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR, new ResponseMess(50, "TMột số RoleGroup không tồn tại hoặc không thuộc Tenant hiện tại" ));
                }

                permission.setRoleGroupList(roleGroups);

                for (RoleGroup roleGroup : roleGroups) {
                    roleGroup.getPermissions().add(permission);
                }
            }

            permissionRepository.save(permission);

            activityLogRepository.save(new ActivityLog(type, ip, 67L, username, content + " - success: " + permission.getNamePermission(), new Date(), "POST"));
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "Thêm quyền thành công"));
        } catch (Exception e) {
            logger.error("Error inserting permission: {}", e.getMessage(), e);
            activityLogRepository.save(new ActivityLog(type, ip, 67L, "admin", content + " - failed: " + e.getMessage(), new Date(), "POST"));
            return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR, new ResponseMess(50, "Lỗi khi thêm quyền: " + e.getMessage()));
        }
    }



    @EnableTenantFilter
    @Override
    public ResponseEntity<?> update(PermissionUpdateDto dto, String ip) {
        String content = "update permission";
        int type = 2;

        try {
            if (dto.getId() == null) {
                return ResponseEntity.badRequest().body(new MessageResponse(Status.NULL, "ID không được để trống", true, false));
            }

            Optional<Permission> optionalPermission = permissionRepository.findById(dto.getId());
            if (optionalPermission.isEmpty()) {
                return ResponseEntity.badRequest().body(new MessageResponse(Status.NULL, "Permission không tồn tại", true, false));
            }

            Permission permission = optionalPermission.get();

            // Kiểm tra tenant
            if (!permission.getTenant().getTenantId().equals(TenantContextHolder.getTenantId())) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new MessageResponse(Status.UNAUTHORIZED, "Không thuộc tenant hiện tại", true, false));
            }

            // Cập nhật thông tin
            if (dto.getNamePermission() != null) permission.setNamePermission(dto.getNamePermission().trim());
            if (dto.getModulePermission() != null) permission.setModulePermission(dto.getModulePermission().trim());
            if (dto.getDescription() != null) permission.setDescription(dto.getDescription().trim());

            permission.setUpdateTime(new Date());
            permission.setUpdateBy(getCurrentUsername());

            // Cập nhật danh sách RoleGroup
            List<RoleGroup> newRoleGroups = new ArrayList<>();
            if (dto.getRoleId() != null && !dto.getRoleId().isEmpty()) {
                newRoleGroups = roleRepository.findAllById(dto.getRoleId()).stream()
                        .filter(rg -> rg.getTenant().getTenantId().equals(TenantContextHolder.getTenantId()))
                        .collect(Collectors.toList());

                if (newRoleGroups.size() != dto.getRoleId().size()) {
                    return ResponseEntity.badRequest().body(new MessageResponse(Status.FAIL, "Một số RoleGroup không tồn tại hoặc sai tenant", true, false));
                }
            }

            // Xóa liên kết cũ ở cả hai chiều
            for (RoleGroup oldRole : permission.getRoleGroupList()) {
                oldRole.getPermissions().remove(permission);
            }

            // Gán mới 2 chiều
            permission.setRoleGroupList(newRoleGroups);
            for (RoleGroup roleGroup : newRoleGroups) {
                roleGroup.getPermissions().add(permission);
            }

            // Lưu lại
            permissionRepository.save(permission);

            activityLogRepository.save(new ActivityLog(type, ip, 67L, getCurrentUsername(), content + " - success: ID " + dto.getId(), new Date(), "PUT"));
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "Cập nhật quyền thành công"));

        } catch (Exception e) {
            logger.error("Error updating permission: {}", e.getMessage(), e);
            activityLogRepository.save(new ActivityLog(type, ip, 67L, "admin", content + " - failed: " + e.getMessage(), new Date(), "PUT"));
            return ResponseHelper.getResponseSearchMess(HttpStatus.INTERNAL_SERVER_ERROR, new ResponseMess(50, "Lỗi khi cập nhật: " + e.getMessage()));
        }
    }

@EnableTenantFilter
    @Override
    public ResponseEntity<?> delete(DeleteDto deleteDto, String ip) {
        String content = "admin permission delete";
        int type = 1;
        try {

            if (!permissionRepository.existsById(Long.valueOf(deleteDto.getId()))) {
                logger.info("permission not exits id: " + deleteDto.getId());
                ActivityLog activityLogSave = new ActivityLog(type,ip, 67L, "admin", content, new Date(), "PUT");
                activityLogRepository.save(activityLogSave);
                return ResponseHelper.getResponseSearchMess(HttpStatus.OK,new ResponseMess(50,"PermissionId not exsits"));
            } else {
                Permission per = permissionRepository.getById(Long.valueOf(deleteDto.getId()));
                per.setDelete(true);
                permissionRepository.delete(per);
                logger.info("delete success permission id: " + deleteDto.getId());
//                User user = userCurrent.getUser();
//                String type = ActivityType.DELETE +" "+ Content.permission;
//                activityLogService.create(user,ip,type,Content.DELETE_PERMISSION);

                logger.info("delete success activity log");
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

    @Override
    public ResponseEntity<?> importExcel(MultipartFile file, String ip) {
        return null;
    }

    @Override
    public ResponseEntity<?> importToDb(MultipartFile multipartfiles, String ip) {
        if (!multipartfiles.isEmpty()) {
            User user = userCurrent.getUser();
            List<PermissionExcelDto> permissionExcelDtos = new ArrayList<>();
            try {
                XSSFWorkbook workbook = new XSSFWorkbook(multipartfiles.getInputStream());
                XSSFSheet sheet = workbook.getSheetAt(0);
                for (int rowIndex = 0; rowIndex <= getNumberOfNonEmptyCells(sheet, 0)-1; rowIndex++) {
                    XSSFRow row = sheet.getRow(rowIndex);
                    if (rowIndex == 0) {
                        continue;
                    }
                    String name = String.valueOf(row.getCell(1).toString());
                    String namePermission = String.valueOf(row.getCell(2).toString());
                    String modulePermission = String.valueOf(row.getCell(3).toString());
                    String description = String.valueOf(row.getCell(4).toString());
                    PermissionExcelDto permissionExcelDto = PermissionExcelDto.builder().nameRole(name)
                            .namePermission(namePermission).modulePermission(modulePermission).description(description).build();
                    permissionExcelDtos.add(permissionExcelDto);
                    System.out.println("permissionExcelDtos---------" + permissionExcelDtos);
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
            if (!permissionExcelDtos.isEmpty()) {
                for (int i = 0; i < permissionExcelDtos.size(); i++) {
                    PermissionInsertDto permissionInsertDto = modelMapper.map(permissionExcelDtos.get(i), PermissionInsertDto.class);
                    this.insert1(permissionInsertDto, ip);
                }
            }
            String type = ActivityType.IMPORT_EXCEL + " "+ Content.permission;
            activityLogService.create(user,ip,type,Content.CREATE_PERMISSION);
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(0, "INSERT SUCCESS"));

        }
        return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50, "Error exception ssss"));

    }

    @Override
    public ResponseEntity<?> getList1(String namePermission, int page, int size, String ip) {
        logger.info("Fetching permissions - IP: {}", ip);

        Pageable pageable = PageRequest.of(page - 1, size); // Vì page trong Spring bắt đầu từ 0

        String tenantId = TenantContextHolder.getTenantId();
        if (tenantId == null) {
            return ResponseEntity.badRequest().body("Missing tenantId");
        }

        // Nếu người dùng không truyền gì, ta dùng chuỗi rỗng để tìm tất cả
        String searchKeyword = (namePermission == null || namePermission.isEmpty()) ? "" : namePermission;

//        Page<Permission> permissionsPage = permissionRepository.findByNamePermissionAndTenant(
//                searchKeyword,
//                tenantId,
//                pageable
//        );
        return ResponseHelper.buildResponse(null, HttpStatus.OK);

    }


    public static int getNumberOfNonEmptyCells(XSSFSheet sheet, int columnIndex) {
        int numOfNonEmptyCells = 0;
        for (int i = 0; i <= sheet.getLastRowNum(); i++) {
            XSSFRow row = sheet.getRow(i);
            if (row != null) {
                XSSFCell cell =     row.getCell(columnIndex);
                if (cell != null && cell.getCellType() != CellType.BLANK) {
                    numOfNonEmptyCells++;
                }
            }
        }
        return numOfNonEmptyCells;
    }

    public ResponseEntity<?> insert1(PermissionInsertDto permissionDto, String ip) {
        try {
            return null;
        } catch (Exception e) {
            logger.error("error: " + e.getMessage());
            return ResponseHelper.getResponseSearchMess(HttpStatus.OK, new ResponseMess(50,"Error exception"));
        }
    }


}
