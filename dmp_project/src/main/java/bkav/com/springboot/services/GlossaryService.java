package bkav.com.springboot.services;

import bkav.com.springboot.models.Dto.DeleteDto;
import bkav.com.springboot.models.Dto.GlossaryCreateDTO;
import bkav.com.springboot.models.Dto.GlossaryDto.GlossaryMapRequest;
import bkav.com.springboot.models.Dto.GlossaryDto.GlossaryRemoveDataDto;
import bkav.com.springboot.models.Dto.GlossaryDto.GlossaryUpdateDto;
import bkav.com.springboot.models.Dto.TagCreateDTO;
import bkav.com.springboot.models.Dto.WorkspaceRemoveDataDto;
import org.springframework.http.ResponseEntity;

public interface GlossaryService {

    ResponseEntity<?> getList(String name, String ip);

    ResponseEntity<?> insert(GlossaryCreateDTO dto, String ip);
//
    ResponseEntity<?> update( GlossaryUpdateDto dto, String ip);
//
    ResponseEntity<?> delete(DeleteDto id, String ip);

    ResponseEntity<?> getSearch(Long id,String keyword ,String ip, int i, int pageSize);

    public ResponseEntity<?>  mapGlossaryToRecord(GlossaryMapRequest request);

    ResponseEntity<?> removeData (GlossaryRemoveDataDto dto, String ip);


}
