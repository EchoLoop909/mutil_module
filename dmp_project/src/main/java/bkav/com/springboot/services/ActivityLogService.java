package bkav.com.springboot.services;

import bkav.com.springboot.models.Dto.DeleteDto;
import bkav.com.springboot.models.Entities.User;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;

public interface ActivityLogService {


    ResponseEntity<?> getList(String name, int page, int size, String startTime, String endTime, String ip);
    ResponseEntity<?> getListLogDaynamic(String name, int page, int size, String startTime, String endTime, String ip);
    ResponseEntity<?> insert(UserDetails userDetails, String ip, String content);
    ResponseEntity<?> create(User user, String ip,String type, String content);
    ResponseEntity<?> delete(DeleteDto deleteDto, String ip);
}
