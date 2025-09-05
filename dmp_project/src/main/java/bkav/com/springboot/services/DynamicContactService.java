package bkav.com.springboot.services;

import bkav.com.springboot.models.Dto.DynamicDto.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public interface DynamicContactService {
    ResponseEntity<?> getList(int page, int size, String name, String domain, String domain_new, Boolean agency, String ip);

    ResponseEntity<?> getListByActive(int page, int size, Long active, String domain, Boolean agency, String ip);

    ResponseEntity<?> getListByActiveNotApproved(int page, int size, String domain, String ip);

    ResponseEntity<?> updateActive(DynamicUpdateActiveDto dto, String ip);

    ResponseEntity<?> insert(DynamicContactInsertDto dynamicContactInsertDto, String ip);

    ResponseEntity<?> createToken(IdDto dto, String ip);

    void exportExcel(HttpServletResponse response) throws IOException;

    void templateExcel(HttpServletResponse response) throws IOException;

    ChartDataDto getChartData();

//    ContactStatusDto  getSumContactStatus( int month ) ;
    ResponseEntity<?> update(DynamicContactUpdateDto dynamicContactUpdateDto, String ip);
    ResponseEntity<?> delete(Long id, String ip);

    ResponseEntity<?> imExcelport(MultipartFile multipartfiles, String ip);

    ResponseEntity<?> reject(IdDto dto, String ip);

    ResponseEntity<?> getListCancel(int page, int size, String domain, String name, String ip);
}
