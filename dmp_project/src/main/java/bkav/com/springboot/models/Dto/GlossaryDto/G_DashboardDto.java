package bkav.com.springboot.models.Dto.GlossaryDto;

import lombok.Data;

import java.util.Date;
@Data
public class G_DashboardDto {
    private Long id;
    private String name;
    private String status;
    private String tags;
    private String dashboardPageId;
    private Date dateCreate;
    private Date dateMotified;
    private String departmentId;
    private String description;
    private Boolean hasfrientUrl;
    private Boolean infographic;
    private String referenceId;

}