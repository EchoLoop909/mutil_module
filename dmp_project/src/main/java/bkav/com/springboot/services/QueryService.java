package bkav.com.springboot.services;

import bkav.com.springboot.models.Dto.DeleteDto;
import bkav.com.springboot.models.Dto.DeleteDtoV2;
import bkav.com.springboot.models.Dto.QueryInsertDto;
import bkav.com.springboot.models.Enum.FactoryType;
import org.springframework.http.ResponseEntity;

import java.util.UUID;

public interface QueryService {

    ResponseEntity<?> excuteQuery(String query, String schemaId, int pageIdx, int pageSize, String ip);

    ResponseEntity<?> save(QueryInsertDto queryInsertDto, String ip);

    ResponseEntity<?> getList(String schemaId, String id, String ip);

    ResponseEntity<?> delete(DeleteDtoV2 deleteDto, String ip);
}
