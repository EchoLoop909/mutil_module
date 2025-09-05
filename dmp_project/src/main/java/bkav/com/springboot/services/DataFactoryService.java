package bkav.com.springboot.services;

import bkav.com.springboot.models.Dto.DataFactoryInsertDto;
import bkav.com.springboot.models.Dto.DeleteNifiDto;
import bkav.com.springboot.models.Enum.FactoryType;
import org.springframework.http.ResponseEntity;

public interface DataFactoryService {

    ResponseEntity<?> getList(String keyword, String id, FactoryType factoryType, int pageIdx, int pageSize, String ip);

    ResponseEntity<?> insert_data (DataFactoryInsertDto factoryInsertDto, String ip);

    ResponseEntity<?> delete(DeleteNifiDto deleteNifiDto, String ip);
}
