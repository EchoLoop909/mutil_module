package bkav.com.springboot.services;

import bkav.com.springboot.models.Dto.DeleteDto;
import bkav.com.springboot.models.Dto.PageDeleteDto;
import bkav.com.springboot.models.Dto.PageDto;
import bkav.com.springboot.models.Dto.PageInsertDto;
import org.springframework.http.ResponseEntity;

public interface PageService {

    Object getList(String name,Long id, int page, int size, String ip);

    Object getListPageByCurrentUser( String ip);

    ResponseEntity<?> insert(PageInsertDto page, String ip);

//    ResponseEntity<?> update(PageDto page, Long id, String ip);
    ResponseEntity<?> update(PageDto page, String ip);


    ResponseEntity<?> delete(DeleteDto deleteDto, String ip);
}
