package bkav.com.springboot.services;

import bkav.com.springboot.models.Dto.*;
import bkav.com.springboot.models.Entities.Workspace;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface WorkspaceService {
    ResponseEntity<?> getlist(Long id, String name , String ip, int pageIdx, int pageSize);
    ResponseEntity<?> insert (WorkspaceInsertDto dto, String ip);
    ResponseEntity<?> insertData (WorkspaceInsertDataDto dto, String ip);
    ResponseEntity<?> update(WorkspaceUpdateDto dto, String ip);
    ResponseEntity<?> delete(DeleteDto id, String ip);
    ResponseEntity<?> getSearch(Long id,String keyword ,String ip, int i, int pageSize);

    ResponseEntity<?> removeData (WorkspaceRemoveDataDto dto, String ip);

}
