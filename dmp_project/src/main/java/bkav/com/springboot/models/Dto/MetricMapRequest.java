package bkav.com.springboot.models.Dto;

import lombok.Data;

@Data
public class MetricMapRequest {
    private String type;
    private String sourceId;
    private Long metricId;
}
