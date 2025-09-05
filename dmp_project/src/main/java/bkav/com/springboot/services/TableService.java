package bkav.com.springboot.services;

import bkav.com.springboot.models.Dto.TableInsertDto;
import bkav.com.springboot.models.Dto.TableUpdateDto;
import bkav.com.springboot.models.Enum.CharacterSet;
import bkav.com.springboot.models.Enum.Collation;
import org.springframework.http.ResponseEntity;

import java.util.UUID;


public interface TableService {

    ResponseEntity<?> insert_data (TableInsertDto tableInsertDto, CharacterSet charSet, Collation collation, String ip);

    ResponseEntity<?> update_data (TableUpdateDto dto, CharacterSet charSet, Collation collation, String ip);

    ResponseEntity<?> delete_data(UUID tableId, String ip);

}
