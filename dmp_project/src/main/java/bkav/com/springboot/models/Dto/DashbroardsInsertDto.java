package bkav.com.springboot.models.Dto;

import lombok.Data;

@Data
public class DashbroardsInsertDto {
    private String name;
    private String status;
    private String tags;
    private String dashboardPageId;
    private String departmentId;
    private String description;
    private Boolean hasfrientUrl;
    private Boolean infographic;
}
