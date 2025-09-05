package bkav.com.springboot.models.Dto;

import lombok.Builder;
import lombok.Data;
import java.util.Date;

@Data
@Builder
public class DomainDto {
    private Long id;
    private String name;
    private String description;
    private boolean isActived;
    private Date createDate;
    private Date updateDate;
    private DomainManageDto domainManageDto;
}
