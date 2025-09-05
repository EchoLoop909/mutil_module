package bkav.com.springboot.models.Dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.util.Date;

@Data
public class JobtitleUpdateDto {

    private Long jobTitlesId;

    private String titleIdHRM;

    private Integer status;

    private Integer priorityLevel;

    private boolean canGetDocumentCome;

    private boolean isClerical;

    private String jobTitlesName;

    private boolean isApproved;

    @JsonIgnore
    private Date modify_time = new Date();
    @JsonIgnore
    private String createBy;
    @JsonIgnore
    private Date create_time;
    @JsonIgnore
    private String updateBy;
}
