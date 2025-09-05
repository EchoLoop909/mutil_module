package bkav.com.springboot.services;

import bkav.com.springboot.models.Dto.DeleteDto;
import bkav.com.springboot.models.Dto.RoleDto;
import bkav.com.springboot.models.Dto.RoleGroupPagePermissionInsertDto;
import bkav.com.springboot.models.Dto.RoleGroupPagePermissionUpdateDto;
import bkav.com.springboot.models.Entities.RoleGroup;
import org.springframework.http.ResponseEntity;

public interface RoleService {

    ResponseEntity<?> getList(String name, Long id, int page, int size, String ip);

    ResponseEntity<?> getListPermisionRole(Long role_id, int page, int size, String ip);

    ResponseEntity<?> insert(RoleGroupPagePermissionInsertDto role, String ip);

    ResponseEntity<?> update(RoleGroupPagePermissionUpdateDto role, String ip);

    ResponseEntity<?> delete(DeleteDto deleteDto, String ip);
//    ResponseEntity<?> findAllPage(Long role_id, int page, int size, String ip);

    Object findAllRoleByTenant(int page, int size, String ip);
}
