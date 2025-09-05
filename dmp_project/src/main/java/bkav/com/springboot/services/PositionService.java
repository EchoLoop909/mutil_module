package bkav.com.springboot.services;

import bkav.com.springboot.models.Dto.DeleteDto;
import bkav.com.springboot.models.Dto.PositionInsertDto;
import bkav.com.springboot.models.Dto.PositionUpdateDto;
import org.springframework.http.ResponseEntity;

public interface PositionService {

    Object get_list(String name, Long id, int pageIdx, int pageSize, String ip);

    ResponseEntity<?> delete(DeleteDto deleteDto, String ip);

    ResponseEntity<?> insert_data(PositionInsertDto positionInsertDto, String ip);

    ResponseEntity<?> update(PositionUpdateDto position,  String ip);

}
