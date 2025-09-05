package bkav.com.springboot.services;

import bkav.com.springboot.models.Dto.DeleteDto;
import bkav.com.springboot.payload.request.ChangePasswordRequest;
import bkav.com.springboot.payload.request.LoginRequest;
import bkav.com.springboot.payload.request.SignupRequest;
import bkav.com.springboot.payload.request.UpdateUserRequest;
import org.springframework.http.ResponseEntity;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public interface AccountService {

    ResponseEntity<?> registerAccount(SignupRequest signUpRequest, String ip);
     // boolean checkRegisterAccount(SignupRequest signUpRequest, String ip);

    ResponseEntity<?> login(HttpServletRequest request, LoginRequest loginRequest, boolean isRemember, String gRecaptchaResponse, String ip);

    ResponseEntity<?> logout(String token, String ip);

    ResponseEntity<?> getList(String name, Long id, int page, int size, String ip);

    ResponseEntity<?> update(UpdateUserRequest updateUserRequest, String ip);

    ResponseEntity<?> delete(DeleteDto deleteDto, String ip);

    ResponseEntity<?> changePassword(ChangePasswordRequest changePasswordRequest, String ip);

    ResponseEntity<?> resetPassword(ChangePasswordRequest changePasswordRequest, String ip);

    ResponseEntity<?> getUserOnline();

    ResponseEntity<?> getSessionOnline();
    Object getListByDeptId(Long deptId, int pageIdx, int pageSize, String ip);
    String checkRegisterAccount(SignupRequest signUpRequest, String ip);
    ResponseEntity<?>  syncSSO(HttpServletResponse response , HttpServletRequest request)   ;

    Object getUserFromDb();

    ResponseEntity<?> compareUsersByUsername();

    public ResponseEntity<?> findAllUsersByTenant(Long roleId , int page, int size);

    ResponseEntity<?> findAllUsersNotInDepartment(Long departmentId , int page, int size);

    ResponseEntity<?> removeUserFromDepartment(Long userId, Long departmentId, String ip);

    ResponseEntity<Object> findDepartmentsUserNotIn(Long userId, int page, int size);

}
