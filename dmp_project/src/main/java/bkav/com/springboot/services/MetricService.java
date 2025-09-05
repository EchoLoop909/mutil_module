package bkav.com.springboot.services;

import bkav.com.springboot.models.Dto.MetricCreateDTO;
import bkav.com.springboot.models.Dto.MetricMapRequest;
import bkav.com.springboot.models.Dto.MetricUpdateDto;
import org.springframework.http.ResponseEntity;

public interface MetricService {

    ResponseEntity<?> getList(Long id, String keyword, String ip, int page, int size);
    ResponseEntity<?> insert(MetricCreateDTO dto, String ip);
    ResponseEntity<?> update(MetricUpdateDto dto, String ip);
    ResponseEntity<?> delete(Long id, String ip);
    ResponseEntity<?> mapMetricToRecord(MetricMapRequest request);

}
