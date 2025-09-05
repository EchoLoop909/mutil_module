package bkav.com.springboot.services;

import bkav.com.springboot.models.Dto.DashbroardsInsertDto;
import bkav.com.springboot.models.Dto.DataflowsInsertDto;
import org.springframework.http.ResponseEntity;

public interface DashbroardsService {
    ResponseEntity<?> insert (DashbroardsInsertDto dto, String ip);
    ResponseEntity<?> update(DashbroardsInsertDto dto, Long id, String ip);
    ResponseEntity<?> delete(Long id, String ip);
    ResponseEntity<?> getlist(Long id,String name,String status ,String ip, int pageIdx, int pageSize);
}
