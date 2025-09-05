package bkav.com.springboot.services;

import org.springframework.http.ResponseEntity;

import java.util.UUID;

public interface DataTableService {
    ResponseEntity<?> getFields(String tableId, String ip, int pageIdx, int pageSize);
    ResponseEntity<?> getData(String tableId, String ip, int pageIdx, int pageSize);
}
