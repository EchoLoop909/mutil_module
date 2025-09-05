package bkav.com.springboot.security.jwt;

import bkav.com.springboot.models.Entities.Permission;
import bkav.com.springboot.models.Entities.RoleGroup;
import bkav.com.springboot.repository.PermissionRepository;
import bkav.com.springboot.repository.RoleRepository;
import bkav.com.springboot.security.services.UserDetailsImpl;
import bkav.com.springboot.tenant.TenantContextHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.PermissionEvaluator;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component("permissionEvaluator")
public class CustomPermissionEvaluator implements PermissionEvaluator {

//    @Override
//    public boolean hasPermission(Authentication authentication, Object accessType, Object permission) {
//        System.out.println("Calling hasPermission!");
//
//        try {
//            if (authentication != null && accessType instanceof String) {
//                System.out.println("da vao day ");
//                List<String> roles = new ArrayList<>();
//                List<String> permissions = new ArrayList<>();
//                authentication.getAuthorities().stream().forEach(r -> {
//                    String rolePer = String.valueOf(r);
//                    roles.add(rolePer.split("_")[0]);
//                    permissions.add(rolePer.split("_")[1]);
//                });
//                if (checkRole(String.valueOf(accessType), roles)) {
//                    return checkPermission(String.valueOf(permission), permissions);
//                }
//                return false;
//            }
//            return false;
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        return false;
//    }

    @Autowired
    private PermissionRepository permissionRepository; // repo để lấy permission từ role

    private static final Logger logger = LoggerFactory.getLogger(CustomPermissionEvaluator.class);

    @Override
    public boolean hasPermission(Authentication authentication, Object targetUri, Object httpMethod) {
        if (authentication == null || !(authentication.getPrincipal() instanceof UserDetailsImpl)) {
            return false;
        }
        logger.info("$$$$$$$$$$---------------------PermissionEvaluator has permission check--------------------$$$$$$$$$$$");
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        List<Long> roleIds = userDetails.getRoles(); // List<Long> chứa các Role ID

        // Lấy tất cả permission theo roleId và tenantId
        List<Permission> permissions = permissionRepository.findPermissionsByRoleIds(roleIds, TenantContextHolder.getTenantId());

        for (Permission permission : permissions) {
            if (permission.getTargetUri() != null &&
                    permission.getHttpMethod() != null &&
                    permission.getTargetUri().equalsIgnoreCase(String.valueOf(targetUri)) &&
                    permission.getHttpMethod().equalsIgnoreCase(String.valueOf(httpMethod))) {
                return true;
            }
        }


        return false;
    }


    private boolean checkPermission(String name, List<String> roles) {
        return roles.stream().anyMatch(user -> user.equalsIgnoreCase(name));
    }

    private boolean checkRole(String name, List<String> roles) {
        return roles.stream().anyMatch(user -> user.equalsIgnoreCase(name));
    }

    @Override
    public boolean hasPermission(Authentication authentication, Serializable serializable, String targetType,
                                 Object permission) {
        return false;
    }
}
