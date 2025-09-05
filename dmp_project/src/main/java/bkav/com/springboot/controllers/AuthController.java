package bkav.com.springboot.controllers;

import bkav.com.springboot.models.Dto.DeleteDto;
import bkav.com.springboot.models.Dto.ResponseMess;
import bkav.com.springboot.models.Entities.User;
import bkav.com.springboot.payload.request.ChangePasswordRequest;
import bkav.com.springboot.payload.request.LoginRequest;
import bkav.com.springboot.payload.request.SignupRequest;
import bkav.com.springboot.payload.request.UpdateUserRequest;
import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.repository.UserRepository;
import bkav.com.springboot.services.AccountService;
import bkav.com.springboot.services.UserService;
import bkav.com.springboot.services.impl.AccountServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.repository.query.Param;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController

@CrossOrigin(maxAge = 3600)
@RequestMapping(PathResources.AUTH)
public class AuthController {

    @Autowired
    private AccountService accountService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AccountServiceImpl.KeycloakClientService keycloakClientService;

    @Autowired
    private AccountServiceImpl accountServiceImpl;

    @Autowired
    private UserService userService;

    //@ApiOperation(value = "", authorizations = {@Authorization(value = "jwtToken")})
    @PostMapping(PathResources.REGISTER)
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignupRequest signUpRequest,
                                          HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return accountService.registerAccount(signUpRequest, ip);
    }


    @CrossOrigin("*")
    @PostMapping(PathResources.LOGIN)
    public ResponseEntity<?> authenticateUser(@Valid @RequestBody LoginRequest loginRequest,
                                              @RequestParam(defaultValue = "false") boolean isRemember,
                                              @Param("gRecaptchaResponse") String gRecaptchaResponse,
                                              HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return accountService.login(httpServletRequest, loginRequest, isRemember, gRecaptchaResponse, ip);
    }

    @GetMapping(PathResources.get_list_by_department)
    public Object getListByUserId(@RequestParam(defaultValue = "1") int pageIdx,
                                  @RequestParam(defaultValue = "100") int pageSize,
                                  @RequestParam(required = true) Long deptId,
                                  HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return accountService.getListByDeptId(deptId,pageIdx - 1, pageSize, ip);
    }

    @GetMapping(PathResources.LOGOUT)
    public ResponseEntity<?> logout(@Param("token") String token, HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return accountService.logout(token, ip);
    }

    //@ApiOperation(value = "", authorizations = {@Authorization(value = "jwtToken")})
    @GetMapping(PathResources.GET_LIST)
    //@PreAuthorize("hasPermission('ADMIN', 'READ') or hasPermission('MANAGER', 'READ')")
    public ResponseEntity<?> getList(@RequestParam(required = false) String name,
                                     @RequestParam(required = false) Long id,
                                     @RequestParam(defaultValue = "1") int page,
                                     @RequestParam(defaultValue = "100") int size,
                                     HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
       // ResponseEntity<?> userList = accountService.getList(name, id, (page - 1), size, ip);
        return accountService.getList(name, id, (page - 1), size, ip);
       //  return accountService.getList(name, id, (page - 1), size, ip);
    }



    //@ApiOperation(value = "", authorizations = {@Authorization(value = "jwtToken")})
    @PostMapping(PathResources.UPDATE)
    //@PreAuthorize("hasPermission('ADMIN', 'UPDATE')")
    public ResponseEntity<?> update(@Valid @RequestBody UpdateUserRequest updateUserRequest,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return accountService.update(updateUserRequest, ip);
    }

    //@ApiOperation(value = "", authorizations = {@Authorization(value = "jwtToken")})
    @PostMapping(PathResources.DELETE)
    //@PreAuthorize("hasPermission('ADMIN', 'DELETE')")
    public ResponseEntity<?> delete(@RequestBody DeleteDto deleteDto,
                                    HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return accountService.delete(deleteDto, ip);
    }

    @PostMapping(PathResources.CHANGE_PASSWORD)
    public ResponseEntity<?> changePassword(@Valid @RequestBody ChangePasswordRequest changePasswordRequest,
                                            HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return accountService.changePassword(changePasswordRequest, ip);
    }

    @PostMapping(PathResources.RESET_PASSWORD)
    //@PreAuthorize("hasPermission('SUPPER', 'RESETPASSWORD')")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ChangePasswordRequest changePasswordRequest,
                                           HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
        return accountService.resetPassword(changePasswordRequest, ip);
    }

    //@ApiOperation(value = "", authorizations = {@Authorization(value = "jwtToken")})
    @PostMapping(PathResources.GET_LIST_SESSION_ONLINE)
    //@PreAuthorize("hasPermission('ADMIN', 'READ') or hasPermission('MANAGER', 'READ')")
    public ResponseEntity<?> getUserOnline(
            HttpServletRequest httpServletRequest) {

        return accountService.getSessionOnline();
    }

    //@ApiOperation(value = "", authorizations = {@Authorization(value = "jwtToken")})
    @PostMapping(PathResources.GET_LIST_USER_ONLINE)
    //@PreAuthorize("hasPermission('ADMIN', 'READ') or hasPermission('MANAGER', 'READ')")
    public ResponseEntity<?> getSessionOnline(
            HttpServletRequest httpServletRequest) {
//        List<UserDetails> list = accountService.getSessionOnline().stream()
//                .filter(e -> !e.equals(e)).collect(Collectors.toList());
        return accountService.getUserOnline();
    }

    @PostMapping(PathResources.SYNC_SSO)
    public ResponseEntity<?> syncSSO( HttpServletRequest request , HttpServletResponse response) throws Exception {

        System.out.println(" call to controller ");

        return  accountService.syncSSO(response, request);
    }

    @GetMapping("/keycloak-users")
    public ResponseEntity<?> getKeycloakUsers() {
        String token = keycloakClientService.getAccessToken();
        List<Map<String, Object>> users = keycloakClientService.getUsersFromKeycloak(token);

        return ResponseEntity.ok(users);
    }

    @GetMapping(PathResources.get_list_user_db)
    public ResponseEntity<List<User>> getList(HttpServletRequest httpServletRequest) {
        try {
            String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
            if (ip == null || ip.isEmpty()) {
                ip = httpServletRequest.getRemoteAddr();
                if ("0:0:0:0:0:0:0:1".equals(ip)) {
                    ip = "127.0.0.1";
                }
            }
            List<User> users = (List<User>) accountService.getUserFromDb();
            return ResponseEntity.ok(users);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Collections.emptyList());
        }
    }


    @PostMapping(PathResources.compare_users)
    public ResponseEntity<?> compareUsers() {
        return accountService.compareUsersByUsername();
    }



    @GetMapping(PathResources.GET_LIST_BY_TENANT)
    //@PreAuthorize("hasPermission('ADMIN', 'READ') or hasPermission('MANAGER', 'READ')")
    public ResponseEntity<?> getListUserByTenant(
                                                 @RequestParam(required = false) Long  roleId,
                                                 @RequestParam(defaultValue = "1") int page,
                                                 @RequestParam(defaultValue = "100") int size,
                                                 HttpServletRequest httpServletRequest) {
        String ip = httpServletRequest.getHeader("X-FORWARDED-FOR");
        ip = httpServletRequest.getRemoteAddr();
        if (ip.equals("0:0:0:0:0:0:0:1")) ip = "127.0.0.1";
//        Page<User> users  = null;
//       try {
//           users = accountService.findAllUsersByTenant(tenantId,roleId ,  page, size);
//       }catch (Exception e) {
//           System.out.println(e.getMessage());
//       }
      return accountService.findAllUsersByTenant(roleId,page,size);
        //  return accountService.getList(name, id, (page - 1), size, ip);
    }

    @GetMapping(PathResources.GET_LIST_USER_NOT_IN_DEPARTMENT)
    public ResponseEntity<?> findAllUsersNotInDepartment(
            @RequestParam(required = false) Long departmentId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpServletRequest request
    ) {
        String ip = request.getHeader("X-FORWARDED-FOR");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        if ("0:0:0:0:0:0:0:1".equals(ip)) {
            ip = "127.0.0.1";
        }

        try {
            return accountService.findAllUsersNotInDepartment(departmentId , page, size);
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Lỗi khi lấy danh sách user không thuộc phòng ban. Chi tiết: " + e.getMessage());
        }
    }

    @DeleteMapping(PathResources.remove_user_from_department)
    public ResponseEntity<?> removeUserFromDepartment(@RequestParam Long userId,
                                                                 @RequestParam Long departmentId,
                                                                 HttpServletRequest request) {
        try {
            String ip = request.getHeader("X-FORWARDED-FOR");
            if (ip == null || ip.isEmpty()) {
                ip = request.getRemoteAddr();
                if ("0:0:0:0:0:0:0:1".equals(ip)) {
                    ip = "127.0.0.1";
                }
            }

            return accountService.removeUserFromDepartment(userId, departmentId, ip);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ResponseMess(50, "Internal server error"));
        }
    }

    @GetMapping(PathResources.GET_LIST_DEPARTMENT_NOT_IN_USER)
    public ResponseEntity<?> findDepartmentsUserNotIn(
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpServletRequest request
    ) {
        // Lấy địa chỉ IP của client
        String ip = request.getHeader("X-FORWARDED-FOR");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        if ("0:0:0:0:0:0:0:1".equals(ip)) {
            ip = "127.0.0.1";
        }

        try {
            return accountService.findDepartmentsUserNotIn(userId, page, size);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Lỗi khi lấy danh sách phòng ban mà user chưa tham gia. Chi tiết: " + e.getMessage());
        }
    }



}
