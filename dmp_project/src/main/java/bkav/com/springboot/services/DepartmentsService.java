package bkav.com.springboot.services;
import bkav.com.springboot.models.Dto.*;
import bkav.com.springboot.models.Entities.Departments;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface DepartmentsService {

    Object getList(String name, Boolean status, String unit, int pageIdx, int pageSize, String ip);
    Object getListByUserId(Long userId, int pageIdx, int pageSize, String ip);
    ResponseEntity<?> insert(DeptInsertDto department, String ip);

    List<Departments> getAllDepartments();

    ResponseEntity<?> insertUser(DeptUserInsertDto dto, String ip);

    ResponseEntity<?> update(DeptUpdateDto department, String ip);

    ResponseEntity<?> updateUserInDept(UserInDeptUpdateDto dto, String ip);

    ResponseEntity<?> delete(DeleteDto deleteDto, String ip);

    ResponseEntity<?> deleteUserInDept(UserInDeptDto dto, String ip);
    public Page<Departments> getDepartmentsByTenantId(Pageable pageable) ;
}
