package bkav.com.springboot.controllers;

import bkav.com.springboot.models.Dto.MetricCreateDTO;
import bkav.com.springboot.models.Dto.MetricMapRequest;
import bkav.com.springboot.models.Dto.MetricUpdateDto;
import bkav.com.springboot.models.Dto.TagMapRequest;
import bkav.com.springboot.payload.util.PathResources;
import bkav.com.springboot.services.MetricService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping(PathResources.METRIC)
public class MetricController {

    private static final Logger logger = LoggerFactory.getLogger(MetricController.class);

    @Autowired
    private MetricService metricService;

    @GetMapping(PathResources.get_list)
    public ResponseEntity<?> getMetrics(
            @RequestParam(required = false) Long id,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            HttpServletRequest request) {

        String ip = extractIp(request);
        return metricService.getList(id, keyword, ip, page -1, size);
    }

    @PostMapping(PathResources.CREATE)
    public ResponseEntity<?> createMetric(
            @RequestBody MetricCreateDTO metricCreateDTO,
            HttpServletRequest request) {

        logger.info("Received metric: {}", metricCreateDTO);
        String ip = extractIp(request);
        return metricService.insert(metricCreateDTO, ip);
    }

    @PutMapping(PathResources.UPDATE)
    public ResponseEntity<?> updateMetric(
            @RequestBody MetricUpdateDto metricUpdateDTO,
            HttpServletRequest request) {

        logger.info("Update metric id={}, data={}", metricUpdateDTO.getId(), metricUpdateDTO);
        String ip = extractIp(request);
        return metricService.update(metricUpdateDTO, ip);
    }

    @DeleteMapping(PathResources.DELETE)
    public ResponseEntity<?> deleteMetric(
            @RequestParam Long id,
            HttpServletRequest request) {

        logger.info("Delete metric id={}", id);
        String ip = extractIp(request);
        return metricService.delete(id, ip);
    }

    @PostMapping(PathResources.add_resource)
    public ResponseEntity<?> map(@RequestBody MetricMapRequest req) {
        return metricService.mapMetricToRecord(req);
    }

    private String extractIp(HttpServletRequest request) {
        String ip = request.getHeader("X-FORWARDED-FOR");
        if (ip == null || ip.isEmpty()) {
            ip = request.getRemoteAddr();
        }
        if ("0:0:0:0:0:0:0:1".equals(ip)) {
            ip = "127.0.0.1";
        }
        return ip;
    }
}
