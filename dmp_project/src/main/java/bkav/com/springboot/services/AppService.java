package bkav.com.springboot.services;

import bkav.com.springboot.models.Dto.AppsInsertDto;
import org.springframework.http.ResponseEntity;

public interface AppService {
    ResponseEntity<?> insert (AppsInsertDto dto, String ip);
    ResponseEntity<?> update(AppsInsertDto dto,Long id, String ip);
    ResponseEntity<?> delete(Long id, String ip);
    ResponseEntity<?> getlist(Long id,String name ,String ip, int pageIdx, int pageSize);
}
