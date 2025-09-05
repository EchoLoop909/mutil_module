package bkav.com.springboot.models.Dto;

import lombok.Data;

import java.util.Date;
@Data
public class DomainUpdateDTO {
    private Long domainId;
    private String name;
    private String description;
//    private Date createdDate;
//    private Date modifiedDate;
//    private boolean isActived;
}
