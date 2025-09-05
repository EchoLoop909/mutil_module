package bkav.com.springboot.services;

import bkav.com.springboot.models.Dto.*;
import bkav.com.springboot.models.Dto.Tag.TagInsertDataDto;
import bkav.com.springboot.models.Dto.Tag.TagInsertDto;
import bkav.com.springboot.models.Dto.Tag.TagRemoveDataDto;
import bkav.com.springboot.models.Entities.Tag;
import org.springframework.http.ResponseEntity;

public interface TagService {

    ResponseEntity<?> getlist(Long id, String name , String ip, int pageIdx, int pageSize);
    ResponseEntity<?> insert (TagInsertDto dto, String ip);
    ResponseEntity<?> insertData (TagInsertDataDto dto, String ip);
    ResponseEntity<?> update(TagUpdateDto dto, String ip);
    ResponseEntity<?> delete(DeleteDto id, String ip);
    ResponseEntity<?> getSearch(Long id,String keyword ,String ip, int i, int pageSize);

    ResponseEntity<?> removeData (TagRemoveDataDto dto, String ip);

}
