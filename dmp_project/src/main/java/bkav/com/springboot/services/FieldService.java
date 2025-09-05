package bkav.com.springboot.services;

import bkav.com.springboot.models.Dto.DataFieldInsertDto;
import bkav.com.springboot.models.Dto.DataFieldUpdateDto;
import bkav.com.springboot.models.Dto.TableInsertDto;
import org.springframework.http.ResponseEntity;


public interface FieldService {

    ResponseEntity<?> insert_dataField(DataFieldInsertDto dto, String ip);

    ResponseEntity<?> update_dataField(DataFieldUpdateDto dto, String ip);

    ResponseEntity<?> delete_dataField(String dataFieldId, String ip);

}
