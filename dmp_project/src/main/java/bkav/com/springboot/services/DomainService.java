package bkav.com.springboot.services;

import bkav.com.springboot.models.DomainMapRequest;
import bkav.com.springboot.models.Dto.*;
import bkav.com.springboot.models.Dto.GlossaryDto.GlossaryMapRequest;
import org.springframework.http.ResponseEntity;

public interface DomainService {
    ResponseEntity<?> insertDomain(DomainInsertDto dto, String ip);
    ResponseEntity<?> updateDomain(DomainUpdateDTO dto, String ip);
    public ResponseEntity<?> delete(DeleteDto deleteDto, String ip);
    ResponseEntity<?> getListDomains(Long id,String name, int pageIdx, int pageSize,String ip);
    public ResponseEntity<?> getSearch(Long id, String keyword, String ip, int page, int pageSize);
//    public ResponseEntity<?> getList(String name, String ip);
    public ResponseEntity<?> mapDomainToRecord(DomainMapRequest request);
    ResponseEntity<?> insertData (DomainInsertDataDto dto, String ip);

    ResponseEntity<?> removeData(DomainRemoveDataDto dto, String ip);
}
