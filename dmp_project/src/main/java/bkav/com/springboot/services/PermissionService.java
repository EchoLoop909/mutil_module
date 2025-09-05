package bkav.com.springboot.services;

import bkav.com.springboot.models.Dto.DeleteDto;
import bkav.com.springboot.models.Dto.PermissionDto;
import bkav.com.springboot.models.Dto.PermissionInsertDto;
import bkav.com.springboot.models.Dto.PermissionUpdateDto;
import bkav.com.springboot.models.Entities.Permission;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

public interface PermissionService {

    Object getList( String name, Long id, int page, int size, String ip);

    ResponseEntity<?> insert(PermissionInsertDto permission, String ip);

    ResponseEntity<?> update(PermissionUpdateDto permission, String ip);

    ResponseEntity<?> delete(DeleteDto deleteDto, String ip);

    public ResponseEntity<?> importExcel(MultipartFile file, String ip);
    public ResponseEntity<?> importToDb(MultipartFile multipartfiles, String ip);

    ResponseEntity<?> getList1(String namePermission, int page, int size, String ip);

}
