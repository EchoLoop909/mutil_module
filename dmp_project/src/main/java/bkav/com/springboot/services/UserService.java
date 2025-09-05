package bkav.com.springboot.services;

import bkav.com.springboot.models.Dto.DeleteDto;
import bkav.com.springboot.models.Dto.UserInsertDto;
import bkav.com.springboot.models.Dto.UserUpdateDto;
import org.springframework.http.ResponseEntity;

public interface UserService {
    Object getList(String fullname, Long id, int pageIdx, int pageSize, String ip);
    ResponseEntity<?> insert(UserInsertDto dto, String ip);
    ResponseEntity<?> update(UserUpdateDto dto, String ip);
    ResponseEntity<?> delete(DeleteDto deleteDto, String ip);
}
