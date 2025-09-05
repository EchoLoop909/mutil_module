package bkav.com.springboot.services;

import bkav.com.springboot.models.Dto.DeleteDto;
import bkav.com.springboot.models.Dto.JobtitleInsertDto;
import bkav.com.springboot.models.Dto.JobtitleUpdateDto;
import org.springframework.http.ResponseEntity;


public interface JobTitleService {

    Object get_list(String JobTitlesName, Long id, int pageIdx, int pageSize, String ip);

    ResponseEntity<?> delete(DeleteDto deleteDto, String ip);

    ResponseEntity<?> insert_data (JobtitleInsertDto jobtitleDto, String ip);

    ResponseEntity<?> update(JobtitleUpdateDto jobtitleDto, String ip);


}
