package bkav.com.springboot.models.Dto;

import bkav.com.springboot.models.Entities.MetricManage;
import lombok.Data;

import java.util.Date;

@Data
public class MetricResponseDTO {
    private Long id;
    private String name;
    private Date dateCreated;
    private Date dateModified;
    private Boolean isActive;
    private MetricManageDTO metricManageDTO;
}
