package bkav.com.springboot.services;

import bkav.com.springboot.models.Dto.ExplorerCreateDTO;
import bkav.com.springboot.models.Dto.ExplorerDto;
import org.springframework.http.ResponseEntity;

public interface ExplorerService {

    ResponseEntity<?> getList( Long id, String ip,int page,int size);

    ResponseEntity<?> insert(ExplorerCreateDTO dto, String ip);

    ResponseEntity<?> update(Long id, ExplorerDto dto, String ip);

    ResponseEntity<?> delete(Long id, String ip);

}
