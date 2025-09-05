package bkav.com.springboot.services;

import bkav.com.springboot.models.Dto.DataflowsInsertDto;
import org.springframework.http.ResponseEntity;

public interface DatawarehouseService {
    ResponseEntity<?> insert (DataflowsInsertDto dto, String ip);
    ResponseEntity<?> update(DataflowsInsertDto dto,Long id, String ip);
    ResponseEntity<?> delete(Long id, String ip);
    ResponseEntity<?> getlist(Long id,String name ,String ip, int pageIdx, int pageSize);
}
